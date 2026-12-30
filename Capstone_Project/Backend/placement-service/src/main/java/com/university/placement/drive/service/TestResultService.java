package com.university.placement.drive.service;

import com.university.placement.drive.client.ApplicationClient;
import com.university.placement.drive.client.NotificationClient;
import com.university.placement.drive.client.StudentClient;
import com.university.placement.drive.dto.ApiResponse;
import com.university.placement.drive.dto.TestResultRequest;
import com.university.placement.drive.entity.PlacementDrive;
import com.university.placement.drive.entity.TestResult;
import com.university.placement.drive.exception.BadRequestException;
import com.university.placement.drive.exception.DuplicateResourceException;
import com.university.placement.drive.exception.ResourceNotFoundException;
import com.university.placement.drive.repository.TestResultRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class TestResultService {

    private static final Logger log = LoggerFactory.getLogger(TestResultService.class);

    private final TestResultRepository testResultRepository;
    private final PlacementDriveService driveService;
    private final ApplicationClient applicationClient;
    private final StudentClient studentClient;
    private final NotificationClient notificationClient;

    public TestResultService(TestResultRepository testResultRepository,
                             PlacementDriveService driveService,
                             ApplicationClient applicationClient,
                             StudentClient studentClient,
                             NotificationClient notificationClient) {
        this.testResultRepository = testResultRepository;
        this.driveService = driveService;
        this.applicationClient = applicationClient;
        this.studentClient = studentClient;
        this.notificationClient = notificationClient;
    }

    public TestResult recordTestResult(TestResultRequest request) {
        PlacementDrive drive = driveService.findDriveById(request.getDriveId());
        if (request.getScore().compareTo(request.getMaxScore()) > 0) {
            throw new BadRequestException("Score cannot exceed max score");
        }
        if (request.getPassingScore().compareTo(request.getMaxScore()) > 0) {
            throw new BadRequestException("Passing score cannot exceed max score");
        }
        if (testResultRepository.existsByDriveIdAndStudentIdAndTestType(
                request.getDriveId(), request.getStudentId(), request.getTestType())) {
            throw new DuplicateResourceException(
                    request.getTestType() + " test result already recorded for student " + request.getStudentId()
                            + " in drive " + request.getDriveId());
        }

        boolean passed = request.getScore().compareTo(request.getPassingScore()) >= 0;

        TestResult result = new TestResult();
        result.setDriveId(request.getDriveId());
        result.setStudentId(request.getStudentId());
        result.setApplicationId(request.getApplicationId());
        result.setTestType(request.getTestType());
        result.setScore(request.getScore());
        result.setMaxScore(request.getMaxScore());
        result.setPassingScore(request.getPassingScore());
        result.setPassed(passed);
        result.setRemarks(request.getRemarks());

        TestResult saved = testResultRepository.save(result);

        // Update linked application status if provided
        if (request.getApplicationId() != null) {
            try {
                Map<String, Object> body = new LinkedHashMap<>();
                body.put("status", passed ? "TEST_CLEARED" : "REJECTED");
                body.put("remarks", request.getTestType() + " test " + (passed ? "passed" : "not cleared")
                        + " (" + request.getScore() + "/" + request.getMaxScore() + ")");
                applicationClient.updateApplicationStatus(request.getApplicationId(), body);
            } catch (Exception ex) {
                log.warn("Failed to update application {} status after test result: {}", request.getApplicationId(), ex.getMessage());
            }
        }

        // Notify student
        sendTestNotification(drive, saved);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<TestResult> getByDrive(Long driveId) {
        return testResultRepository.findByDriveId(driveId);
    }

    @Transactional(readOnly = true)
    public List<TestResult> getByStudent(Long studentId) {
        return testResultRepository.findByStudentId(studentId);
    }

    @Transactional(readOnly = true)
    public List<TestResult> getByApplication(Long applicationId) {
        return testResultRepository.findByApplicationId(applicationId);
    }

    @Transactional(readOnly = true)
    public TestResult getById(Long id) {
        return testResultRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Test result not found with id: " + id));
    }

    private void sendTestNotification(PlacementDrive drive, TestResult result) {
        try {
            ApiResponse<Map<String, Object>> studentRes = studentClient.getStudentById(result.getStudentId());
            Map<String, Object> student = studentRes != null ? studentRes.getData() : null;
            if (student == null) return;

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("studentId", result.getStudentId());
            payload.put("userId", student.get("userId"));
            payload.put("recipientEmail", student.get("email"));
            payload.put("type", "TEST_RESULT");
            payload.put("referenceId", result.getId());
            payload.put("title", drive.getCompanyName() + " - " + result.getTestType() + " Test Result");
            payload.put("message", String.format(
                    "Your %s test result for %s (%s): Score %s/%s (Passing: %s). Status: %s.",
                    result.getTestType(), drive.getCompanyName(), drive.getJobRole(),
                    result.getScore(), result.getMaxScore(), result.getPassingScore(),
                    result.isPassed() ? "PASSED" : "NOT CLEARED"
            ));
            notificationClient.sendNotification(payload);
        } catch (Exception ex) {
            log.warn("Failed to send test result notification: {}", ex.getMessage());
        }
    }
}
