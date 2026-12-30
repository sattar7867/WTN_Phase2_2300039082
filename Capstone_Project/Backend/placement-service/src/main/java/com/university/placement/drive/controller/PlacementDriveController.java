package com.university.placement.drive.controller;

import com.university.placement.drive.dto.ApiResponse;
import com.university.placement.drive.dto.DriveRequest;
import com.university.placement.drive.dto.DriveResponse;
import com.university.placement.drive.entity.DriveStatus;
import com.university.placement.drive.service.PlacementDriveService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/drives")
public class PlacementDriveController {

    private final PlacementDriveService driveService;

    public PlacementDriveController(PlacementDriveService driveService) {
        this.driveService = driveService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('COMPANY', 'ADMIN')")
    public ResponseEntity<ApiResponse<DriveResponse>> createDrive(@Valid @RequestBody DriveRequest request) {
        DriveResponse created = driveService.createDrive(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Placement drive created and eligible students notified", created));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<DriveResponse>>> getAllDrives(
            @RequestParam(required = false) DriveStatus status,
            @RequestParam(required = false) Long companyId) {
        return ResponseEntity.ok(ApiResponse.ok("Placement drives fetched", driveService.getAllDrives(status, companyId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DriveResponse>> getDriveById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Placement drive fetched", driveService.getDriveById(id)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('COMPANY', 'ADMIN')")
    public ResponseEntity<ApiResponse<DriveResponse>> updateDrive(
            @PathVariable Long id,
            @Valid @RequestBody DriveRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Placement drive updated", driveService.updateDrive(id, request)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('COMPANY', 'ADMIN')")
    public ResponseEntity<ApiResponse<DriveResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam DriveStatus status) {
        return ResponseEntity.ok(ApiResponse.ok("Drive status updated", driveService.updateDriveStatus(id, status)));
    }

    @PostMapping("/{id}/notify-eligible")
    @PreAuthorize("hasAnyRole('COMPANY', 'ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> notifyEligible(@PathVariable Long id) {
        int notified = driveService.notifyEligibleStudents(id);
        return ResponseEntity.ok(ApiResponse.ok("Eligible students notified", Map.of("driveId", id, "notifiedCount", notified)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteDrive(@PathVariable Long id) {
        driveService.deleteDrive(id);
        return ResponseEntity.ok(ApiResponse.ok("Placement drive deleted", null));
    }
}
