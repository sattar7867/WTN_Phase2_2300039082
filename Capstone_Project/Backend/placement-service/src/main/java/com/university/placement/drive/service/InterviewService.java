package com.university.placement.drive.service;

import com.university.placement.drive.client.ApplicationClient;
import com.university.placement.drive.client.NotificationClient;
import com.university.placement.drive.client.StudentClient;
import com.university.placement.drive.dto.ApiResponse;
import com.university.placement.drive.dto.InterviewRequest;
import com.university.placement.drive.dto.InterviewResultUpdateRequest;
import com.university.placement.drive.entity.InterviewSchedule;
import com.university.placement.drive.entity.PlacementDrive;
import com.university.placement.drive.exception.ResourceNotFoundException;
import com.university.placement.drive.repository.InterviewScheduleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class InterviewService {

    private static final Logger log = LoggerFactory.getLogger(InterviewService.class);

    private final InterviewScheduleRepository interviewRepository;
    private final PlacementDriveService driveService;
    private final ApplicationClient applicationClient;
    private final StudentClient studentClient;
    private final NotificationClient notificationClient;

    public InterviewService(InterviewScheduleRepository interviewRepository,
                            PlacementDriveService driveService,
                            ApplicationClient applicationClient,
                            StudentClient studentClient,
                            NotificationClient notificationClient) {
        this.interviewRepository = interviewRepository;
        this.driveService = driveService;
        this.applicationClient = applicationClient;
        this.studentClient = studentClient;
        this.notificationClient = notificationClient;
    }

    public InterviewSchedule scheduleInterview(InterviewRequest request) {
        PlacementDrive drive = driveService.findDriveById(request.getDriveId());

        InterviewSchedule interview = new InterviewSchedule();
        interview.setDriveId(request.getDriveId());
        interview.setStudentId(request.getStudentId());
        interview.setApplicationId(request.getApplicationId());
        interview.setRoundName(request.getRoundName().trim());
        interview.setInterviewType(request.getInterviewType());
        interview.setScheduledAt(request.getScheduledAt());
        interview.setMode(request.getMode() == null ? InterviewSchedule.InterviewMode.ONLINE : request.getMode());
        interview.setMeetingLinkOrVenue(request.getMeetingLinkOrVenue().trim());
        interview.setInterviewerName(request.getInterviewerName());
        interview.setStatus(InterviewSchedule.InterviewStatus.SCHEDULED);
        interview.setResult(InterviewSchedule.InterviewResult.PENDING);

        InterviewSchedule saved = interviewRepository.save(interview);

        if (request.getApplicationId() != null) {
            try {
                Map<String, Object> body = new LinkedHashMap<>();
                body.put("status", "INTERVIEW_SCHEDULED");
                body.put("remarks", "Interview scheduled: " + saved.getRoundName() + " at " + saved.getScheduledAt());
                applicationClient.updateApplicationStatus(request.getApplicationId(), body);
            } catch (Exception ex) {
                log.warn("Failed to update application {} status on interview schedule: {}", request.getApplicationId(), ex.getMessage());
            }
        }

        notifyStudent(drive, saved, "INTERVIEW_SCHEDULED",
                "Interview Scheduled: " + drive.getCompanyName() + " - " + saved.getRoundName(),
                String.format("Your %s interview (%s) for %s is scheduled at %s (%s). Link/Venue: %s",
                        saved.getInterviewType(), saved.getRoundName(), drive.getCompanyName(),
                        saved.getScheduledAt(), saved.getMode(), saved.getMeetingLinkOrVenue()));

        return saved;
    }

    public InterviewSchedule updateInterviewResult(Long id, InterviewResultUpdateRequest request) {
        InterviewSchedule interview = findById(id);
        PlacementDrive drive = driveService.findDriveById(interview.getDriveId());
        interview.setStatus(request.getStatus());
        interview.setResult(request.getResult());
        interview.setFeedback(request.getFeedback());
        InterviewSchedule saved = interviewRepository.save(interview);

        notifyStudent(drive, saved, "STATUS_UPDATED",
                "Interview Update: " + drive.getCompanyName() + " - " + saved.getRoundName(),
                String.format("Your %s interview result for %s is %s. %s",
                        saved.getRoundName(), drive.getCompanyName(), saved.getResult(),
                        saved.getFeedback() == null ? "" : "Feedback: " + saved.getFeedback()));

        return saved;
    }

    @Transactional(readOnly = true)
    public InterviewSchedule findById(Long id) {
        return interviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interview schedule not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<InterviewSchedule> getByDrive(Long driveId) {
        return interviewRepository.findByDriveId(driveId);
    }

    @Transactional(readOnly = true)
    public List<InterviewSchedule> getByStudent(Long studentId) {
        return interviewRepository.findByStudentId(studentId);
    }

    private void notifyStudent(PlacementDrive drive, InterviewSchedule interview, String type, String title, String message) {
        try {
            ApiResponse<Map<String, Object>> studentRes = studentClient.getStudentById(interview.getStudentId());
            Map<String, Object> student = studentRes != null ? studentRes.getData() : null;
            if (student == null) return;

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("studentId", interview.getStudentId());
            payload.put("userId", student.get("userId"));
            payload.put("recipientEmail", student.get("email"));
            payload.put("type", type);
            payload.put("referenceId", interview.getId());
            payload.put("title", title);
            payload.put("message", message);
            notificationClient.sendNotification(payload);
        } catch (Exception ex) {
            log.warn("Failed to send interview notification: {}", ex.getMessage());
        }
    }
}
