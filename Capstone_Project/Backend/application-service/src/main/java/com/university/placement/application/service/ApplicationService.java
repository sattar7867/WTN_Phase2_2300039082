package com.university.placement.application.service;

import com.university.placement.application.client.EligibilityClient;
import com.university.placement.application.client.NotificationClient;
import com.university.placement.application.client.PlacementClient;
import com.university.placement.application.client.StudentClient;
import com.university.placement.application.dto.ApiResponse;
import com.university.placement.application.dto.ApplicationRequest;
import com.university.placement.application.dto.ApplicationStatsResponse;
import com.university.placement.application.dto.StatusUpdateRequest;
import com.university.placement.application.entity.Application;
import com.university.placement.application.entity.ApplicationStatus;
import com.university.placement.application.exception.DuplicateApplicationException;
import com.university.placement.application.exception.EligibilityException;
import com.university.placement.application.exception.ResourceNotFoundException;
import com.university.placement.application.repository.ApplicationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
@Transactional
public class ApplicationService {

    private static final Logger log = LoggerFactory.getLogger(ApplicationService.class);

    private final ApplicationRepository applicationRepository;
    private final StudentClient studentClient;
    private final PlacementClient placementClient;
    private final EligibilityClient eligibilityClient;
    private final NotificationClient notificationClient;

    public ApplicationService(ApplicationRepository applicationRepository,
                              StudentClient studentClient,
                              PlacementClient placementClient,
                              EligibilityClient eligibilityClient,
                              NotificationClient notificationClient) {
        this.applicationRepository = applicationRepository;
        this.studentClient = studentClient;
        this.placementClient = placementClient;
        this.eligibilityClient = eligibilityClient;
        this.notificationClient = notificationClient;
    }

    public Application apply(ApplicationRequest request) {
        // 1. Duplicate application prevention
        if (applicationRepository.existsByStudentIdAndDriveId(request.getStudentId(), request.getDriveId())) {
            throw new DuplicateApplicationException(
                    "Student " + request.getStudentId() + " has already applied to drive " + request.getDriveId());
        }

        // 2. Fetch drive details & verify open + deadline
        ApiResponse<Map<String, Object>> driveRes = placementClient.getDriveById(request.getDriveId());
        if (driveRes == null || driveRes.getData() == null) {
            throw new ResourceNotFoundException("Placement drive not found with id: " + request.getDriveId());
        }
        Map<String, Object> drive = driveRes.getData();
        String driveStatus = String.valueOf(drive.get("status"));
        if (!"OPEN".equalsIgnoreCase(driveStatus)) {
            throw new EligibilityException("Cannot apply: placement drive is currently " + driveStatus);
        }
        Object deadlineObj = drive.get("applicationDeadline");
        if (deadlineObj != null) {
            LocalDate deadline = LocalDate.parse(String.valueOf(deadlineObj));
            if (LocalDate.now().isAfter(deadline)) {
                throw new EligibilityException("Application deadline (" + deadline + ") has passed");
            }
        }

        // 3. Verify eligibility via EligibilityService (CGPA, branch, backlogs)
        ApiResponse<Map<String, Object>> eligRes =
                eligibilityClient.checkEligibility(request.getStudentId(), request.getDriveId());
        if (eligRes == null || eligRes.getData() == null) {
            throw new EligibilityException("Unable to verify eligibility for drive " + request.getDriveId());
        }
        Map<String, Object> eligData = eligRes.getData();
        boolean eligible = Boolean.TRUE.equals(eligData.get("eligible"));
        if (!eligible) {
            throw new EligibilityException("Student is not eligible to apply: " + eligData.get("reasons"));
        }

        // 4. Fetch student details snapshot
        ApiResponse<Map<String, Object>> studentRes = studentClient.getStudentById(request.getStudentId());
        if (studentRes == null || studentRes.getData() == null) {
            throw new ResourceNotFoundException("Student not found with id: " + request.getStudentId());
        }
        Map<String, Object> student = studentRes.getData();

        Application application = new Application();
        application.setStudentId(request.getStudentId());
        application.setUserId(student.get("userId") != null ? Long.valueOf(String.valueOf(student.get("userId"))) : null);
        application.setStudentRollNumber(String.valueOf(student.get("rollNumber")));
        application.setStudentName(String.valueOf(student.get("fullName")));
        application.setStudentEmail(String.valueOf(student.get("email")));
        application.setStudentBranch(String.valueOf(student.get("branch")));
        application.setStudentCgpa(new BigDecimal(String.valueOf(student.get("cgpa"))));
        application.setDriveId(request.getDriveId());
        application.setCompanyName(String.valueOf(drive.get("companyName")));
        application.setDriveTitle(String.valueOf(drive.get("title")));
        application.setJobRole(String.valueOf(drive.get("jobRole")));
        application.setResumeUrl(request.getResumeUrl() != null && !request.getResumeUrl().isBlank()
                ? request.getResumeUrl()
                : (student.get("resumeUrl") != null ? String.valueOf(student.get("resumeUrl")) : null));
        application.setCoverNote(request.getCoverNote());
        application.setStatus(ApplicationStatus.APPLIED);

        Application saved = applicationRepository.save(application);

        // 5. Send notification
        sendNotification(saved, "APPLICATION_SUBMITTED",
                "Application Submitted: " + saved.getCompanyName(),
                String.format("Your application for %s (%s) at %s has been received. Application ID: %d",
                        saved.getDriveTitle(), saved.getJobRole(), saved.getCompanyName(), saved.getId()));

        return saved;
    }

    @Transactional(readOnly = true)
    public List<Application> getAllApplications() {
        return applicationRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Application getById(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<Application> getByStudent(Long studentId) {
        return applicationRepository.findByStudentIdOrderByAppliedAtDesc(studentId);
    }

    @Transactional(readOnly = true)
    public List<Application> getByDrive(Long driveId, ApplicationStatus status) {
        if (status != null) {
            return applicationRepository.findByDriveIdAndStatusOrderByAppliedAtDesc(driveId, status);
        }
        return applicationRepository.findByDriveIdOrderByAppliedAtDesc(driveId);
    }

    public Application updateStatus(Long id, StatusUpdateRequest request) {
        Application application = getById(id);
        application.setStatus(request.getStatus());
        application.setRemarks(request.getRemarks());
        Application saved = applicationRepository.save(application);

        sendNotification(saved, "STATUS_UPDATED",
                "Application Status Update: " + saved.getCompanyName(),
                String.format("Your application status for %s at %s is now %s. %s",
                        saved.getJobRole(), saved.getCompanyName(), saved.getStatus(),
                        saved.getRemarks() == null ? "" : "Remarks: " + saved.getRemarks()));
        return saved;
    }

    public Application withdraw(Long id) {
        Application application = getById(id);
        if (application.getStatus() == ApplicationStatus.SELECTED) {
            throw new EligibilityException("Cannot withdraw an application that is already SELECTED");
        }
        application.setStatus(ApplicationStatus.WITHDRAWN);
        application.setRemarks("Withdrawn by student");
        return applicationRepository.save(application);
    }

    @Transactional(readOnly = true)
    public ApplicationStatsResponse getStats() {
        Map<String, Long> breakdown = new LinkedHashMap<>();
        for (ApplicationStatus s : ApplicationStatus.values()) {
            breakdown.put(s.name(), 0L);
        }
        for (Object[] row : applicationRepository.getStatusCounts()) {
            breakdown.put(String.valueOf(row[0]), ((Number) row[1]).longValue());
        }
        return new ApplicationStatsResponse(applicationRepository.count(), breakdown);
    }

    private void sendNotification(Application app, String type, String title, String message) {
        try {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("studentId", app.getStudentId());
            payload.put("userId", app.getUserId());
            payload.put("recipientEmail", app.getStudentEmail());
            payload.put("type", type);
            payload.put("referenceId", app.getId());
            payload.put("title", title);
            payload.put("message", message);
            notificationClient.sendNotification(payload);
        } catch (Exception ex) {
            log.warn("Could not send application notification for app {}: {}", app.getId(), ex.getMessage());
        }
    }
}
