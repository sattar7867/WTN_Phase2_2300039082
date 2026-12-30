package com.university.placement.drive.service;

import com.university.placement.drive.client.CompanyClient;
import com.university.placement.drive.client.EligibilityClient;
import com.university.placement.drive.client.NotificationClient;
import com.university.placement.drive.dto.ApiResponse;
import com.university.placement.drive.dto.DriveRequest;
import com.university.placement.drive.dto.DriveResponse;
import com.university.placement.drive.entity.DriveStatus;
import com.university.placement.drive.entity.PlacementDrive;
import com.university.placement.drive.exception.BadRequestException;
import com.university.placement.drive.exception.ResourceNotFoundException;
import com.university.placement.drive.repository.PlacementDriveRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional
public class PlacementDriveService {

    private static final Logger log = LoggerFactory.getLogger(PlacementDriveService.class);

    private final PlacementDriveRepository driveRepository;
    private final CompanyClient companyClient;
    private final EligibilityClient eligibilityClient;
    private final NotificationClient notificationClient;

    public PlacementDriveService(PlacementDriveRepository driveRepository,
                                 CompanyClient companyClient,
                                 EligibilityClient eligibilityClient,
                                 NotificationClient notificationClient) {
        this.driveRepository = driveRepository;
        this.companyClient = companyClient;
        this.eligibilityClient = eligibilityClient;
        this.notificationClient = notificationClient;
    }

    public DriveResponse createDrive(DriveRequest request) {
        if (request.getDriveDate().isBefore(request.getApplicationDeadline())) {
            throw new BadRequestException("Drive date cannot be earlier than the application deadline");
        }

        // Verify company exists and is APPROVED via CompanyService
        ApiResponse<Map<String, Object>> companyRes = companyClient.getCompanyById(request.getCompanyId());
        if (companyRes == null || companyRes.getData() == null) {
            throw new ResourceNotFoundException("Company not found with id: " + request.getCompanyId());
        }
        Map<String, Object> company = companyRes.getData();
        String verificationStatus = String.valueOf(company.get("verificationStatus"));
        if (!"APPROVED".equalsIgnoreCase(verificationStatus)) {
            throw new BadRequestException("Company must be APPROVED by placement admin before creating a drive. Current status: " + verificationStatus);
        }
        String companyName = String.valueOf(company.get("companyName"));

        PlacementDrive drive = new PlacementDrive();
        drive.setCompanyId(request.getCompanyId());
        drive.setCompanyName(companyName);
        drive.setTitle(request.getTitle().trim());
        drive.setJobRole(request.getJobRole().trim());
        drive.setDescription(request.getDescription());
        drive.setPackageLpa(request.getPackageLpa());
        drive.setLocation(request.getLocation().trim());
        drive.setMinCgpa(request.getMinCgpa());
        drive.setAllowedBranches(normalizeBranches(request.getAllowedBranches()));
        drive.setMaxBacklogs(request.getMaxBacklogs());
        drive.setApplicationDeadline(request.getApplicationDeadline());
        drive.setDriveDate(request.getDriveDate());
        drive.setOpenings(request.getOpenings());
        drive.setStatus(DriveStatus.OPEN);

        PlacementDrive saved = driveRepository.save(drive);
        notifyEligibleStudentsAboutDrive(saved);
        return DriveResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public List<DriveResponse> getAllDrives(DriveStatus status, Long companyId) {
        List<PlacementDrive> drives;
        if (companyId != null) {
            drives = driveRepository.findByCompanyId(companyId);
        } else if (status != null) {
            drives = driveRepository.findByStatus(status);
        } else {
            drives = driveRepository.findAll();
        }
        return drives.stream().map(DriveResponse::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public DriveResponse getDriveById(Long id) {
        return DriveResponse.fromEntity(findDriveById(id));
    }

    public DriveResponse updateDrive(Long id, DriveRequest request) {
        if (request.getDriveDate().isBefore(request.getApplicationDeadline())) {
            throw new BadRequestException("Drive date cannot be earlier than the application deadline");
        }
        PlacementDrive drive = findDriveById(id);
        drive.setTitle(request.getTitle().trim());
        drive.setJobRole(request.getJobRole().trim());
        drive.setDescription(request.getDescription());
        drive.setPackageLpa(request.getPackageLpa());
        drive.setLocation(request.getLocation().trim());
        drive.setMinCgpa(request.getMinCgpa());
        drive.setAllowedBranches(normalizeBranches(request.getAllowedBranches()));
        drive.setMaxBacklogs(request.getMaxBacklogs());
        drive.setApplicationDeadline(request.getApplicationDeadline());
        drive.setDriveDate(request.getDriveDate());
        drive.setOpenings(request.getOpenings());

        return DriveResponse.fromEntity(driveRepository.save(drive));
    }

    public DriveResponse updateDriveStatus(Long id, DriveStatus status) {
        PlacementDrive drive = findDriveById(id);
        drive.setStatus(status);
        return DriveResponse.fromEntity(driveRepository.save(drive));
    }

    public void deleteDrive(Long id) {
        driveRepository.delete(findDriveById(id));
    }

    public int notifyEligibleStudents(Long driveId) {
        PlacementDrive drive = findDriveById(driveId);
        return notifyEligibleStudentsAboutDrive(drive);
    }

    private int notifyEligibleStudentsAboutDrive(PlacementDrive drive) {
        try {
            ApiResponse<List<Map<String, Object>>> res = eligibilityClient.getEligibleStudentsForDrive(drive.getId());
            if (res == null || res.getData() == null || res.getData().isEmpty()) {
                return 0;
            }
            List<Map<String, Object>> recipients = new ArrayList<>();
            for (Map<String, Object> student : res.getData()) {
                Map<String, Object> recipient = new LinkedHashMap<>();
                recipient.put("studentId", student.get("id"));
                recipient.put("email", student.get("email"));
                recipient.put("userId", student.get("userId"));
                recipients.add(recipient);
            }
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("type", "DRIVE_CREATED");
            payload.put("referenceId", drive.getId());
            payload.put("title", "New Placement Drive: " + drive.getCompanyName() + " - " + drive.getJobRole());
            payload.put("message", String.format(
                    "You are eligible for %s (%s, %.2f LPA). Min CGPA: %.2f, Max Backlogs: %d. Apply before %s.",
                    drive.getCompanyName(), drive.getJobRole(), drive.getPackageLpa(),
                    drive.getMinCgpa(), drive.getMaxBacklogs(), drive.getApplicationDeadline()
            ));
            payload.put("recipients", recipients);
            notificationClient.sendBulkNotifications(payload);
            return recipients.size();
        } catch (Exception ex) {
            log.warn("Could not notify eligible students for drive {}: {}", drive.getId(), ex.getMessage());
            return 0;
        }
    }

    public PlacementDrive findDriveById(Long id) {
        return driveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Placement drive not found with id: " + id));
    }

    private String normalizeBranches(String rawBranches) {
        return Arrays.stream(rawBranches.split(","))
                .map(String::trim)
                .map(String::toUpperCase)
                .filter(s -> !s.isBlank())
                .distinct()
                .reduce((a, b) -> a + "," + b)
                .orElse("ALL");
    }
}
