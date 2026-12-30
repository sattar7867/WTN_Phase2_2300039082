package com.university.placement.drive.service;

import com.university.placement.drive.client.ApplicationClient;
import com.university.placement.drive.client.NotificationClient;
import com.university.placement.drive.client.StudentClient;
import com.university.placement.drive.dto.ApiResponse;
import com.university.placement.drive.dto.FinalSelectionRequest;
import com.university.placement.drive.entity.FinalSelection;
import com.university.placement.drive.entity.PlacementDrive;
import com.university.placement.drive.exception.DuplicateResourceException;
import com.university.placement.drive.exception.ResourceNotFoundException;
import com.university.placement.drive.repository.FinalSelectionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class FinalSelectionService {

    private static final Logger log = LoggerFactory.getLogger(FinalSelectionService.class);

    private final FinalSelectionRepository selectionRepository;
    private final PlacementDriveService driveService;
    private final StudentClient studentClient;
    private final ApplicationClient applicationClient;
    private final NotificationClient notificationClient;

    public FinalSelectionService(FinalSelectionRepository selectionRepository,
                                 PlacementDriveService driveService,
                                 StudentClient studentClient,
                                 ApplicationClient applicationClient,
                                 NotificationClient notificationClient) {
        this.selectionRepository = selectionRepository;
        this.driveService = driveService;
        this.studentClient = studentClient;
        this.applicationClient = applicationClient;
        this.notificationClient = notificationClient;
    }

    public FinalSelection recordSelection(FinalSelectionRequest request) {
        PlacementDrive drive = driveService.findDriveById(request.getDriveId());
        if (selectionRepository.findByDriveIdAndStudentId(request.getDriveId(), request.getStudentId()).isPresent()) {
            throw new DuplicateResourceException("Final selection decision already recorded for student "
                    + request.getStudentId() + " in drive " + request.getDriveId());
        }

        BigDecimal packageLpa = request.getOfferedPackageLpa() != null
                ? request.getOfferedPackageLpa()
                : drive.getPackageLpa();

        FinalSelection selection = new FinalSelection();
        selection.setDriveId(request.getDriveId());
        selection.setStudentId(request.getStudentId());
        selection.setApplicationId(request.getApplicationId());
        selection.setCompanyName(drive.getCompanyName());
        selection.setJobRole(drive.getJobRole());
        selection.setOfferedPackageLpa(request.getStatus() == FinalSelection.SelectionStatus.SELECTED ? packageLpa : BigDecimal.ZERO);
        selection.setStatus(request.getStatus());
        selection.setOfferLetterUrl(request.getOfferLetterUrl());
        selection.setRemarks(request.getRemarks());

        FinalSelection saved = selectionRepository.save(selection);

        // Update StudentService placement status when SELECTED
        if (request.getStatus() == FinalSelection.SelectionStatus.SELECTED) {
            try {
                Map<String, Object> body = new LinkedHashMap<>();
                body.put("placementStatus", "PLACED");
                body.put("placedCompany", drive.getCompanyName());
                body.put("offeredPackageLpa", packageLpa);
                studentClient.updatePlacementStatus(request.getStudentId(), body);
            } catch (Exception ex) {
                log.warn("Failed to update student {} placement status: {}", request.getStudentId(), ex.getMessage());
            }
        }

        // Update ApplicationService status
        if (request.getApplicationId() != null) {
            try {
                Map<String, Object> body = new LinkedHashMap<>();
                body.put("status", request.getStatus() == FinalSelection.SelectionStatus.SELECTED ? "SELECTED"
                        : request.getStatus() == FinalSelection.SelectionStatus.REJECTED ? "REJECTED" : "SHORTLISTED");
                body.put("remarks", request.getRemarks() != null ? request.getRemarks()
                        : "Final selection decision: " + request.getStatus());
                applicationClient.updateApplicationStatus(request.getApplicationId(), body);
            } catch (Exception ex) {
                log.warn("Failed to update application {} status: {}", request.getApplicationId(), ex.getMessage());
            }
        }

        // Send notification
        notifyStudent(saved);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<FinalSelection> getAll() {
        return selectionRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<FinalSelection> getByDrive(Long driveId) {
        return selectionRepository.findByDriveId(driveId);
    }

    @Transactional(readOnly = true)
    public List<FinalSelection> getByStudent(Long studentId) {
        return selectionRepository.findByStudentId(studentId);
    }

    @Transactional(readOnly = true)
    public FinalSelection getById(Long id) {
        return selectionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Selection record not found with id: " + id));
    }

    private void notifyStudent(FinalSelection selection) {
        try {
            ApiResponse<Map<String, Object>> studentRes = studentClient.getStudentById(selection.getStudentId());
            Map<String, Object> student = studentRes != null ? studentRes.getData() : null;
            if (student == null) return;

            String type = selection.getStatus() == FinalSelection.SelectionStatus.SELECTED
                    ? "FINAL_SELECTION" : "REJECTION";
            String title = selection.getStatus() == FinalSelection.SelectionStatus.SELECTED
                    ? "Congratulations! Selected by " + selection.getCompanyName()
                    : "Application Update from " + selection.getCompanyName();
            String message = selection.getStatus() == FinalSelection.SelectionStatus.SELECTED
                    ? String.format("Congratulations! You have been SELECTED for %s at %s with a package of %s LPA.",
                    selection.getJobRole(), selection.getCompanyName(), selection.getOfferedPackageLpa())
                    : String.format("Your final status for %s at %s is %s. %s",
                    selection.getJobRole(), selection.getCompanyName(), selection.getStatus(),
                    selection.getRemarks() == null ? "" : selection.getRemarks());

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("studentId", selection.getStudentId());
            payload.put("userId", student.get("userId"));
            payload.put("recipientEmail", student.get("email"));
            payload.put("type", type);
            payload.put("referenceId", selection.getId());
            payload.put("title", title);
            payload.put("message", message);
            notificationClient.sendNotification(payload);
        } catch (Exception ex) {
            log.warn("Failed to send final selection notification: {}", ex.getMessage());
        }
    }
}
