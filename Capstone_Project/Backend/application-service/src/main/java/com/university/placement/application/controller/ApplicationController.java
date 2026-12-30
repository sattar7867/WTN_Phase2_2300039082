package com.university.placement.application.controller;

import com.university.placement.application.dto.ApiResponse;
import com.university.placement.application.dto.ApplicationRequest;
import com.university.placement.application.dto.ApplicationStatsResponse;
import com.university.placement.application.dto.StatusUpdateRequest;
import com.university.placement.application.entity.Application;
import com.university.placement.application.entity.ApplicationStatus;
import com.university.placement.application.service.ApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<ApiResponse<Application>> apply(@Valid @RequestBody ApplicationRequest request) {
        Application created = applicationService.apply(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Application submitted successfully", created));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPANY')")
    public ResponseEntity<ApiResponse<List<Application>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok("Applications fetched", applicationService.getAllApplications()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Application>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Application fetched", applicationService.getById(id)));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<Application>>> getByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(ApiResponse.ok("Student applications fetched", applicationService.getByStudent(studentId)));
    }

    @GetMapping("/drive/{driveId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPANY')")
    public ResponseEntity<ApiResponse<List<Application>>> getByDrive(
            @PathVariable Long driveId,
            @RequestParam(required = false) ApplicationStatus status) {
        return ResponseEntity.ok(ApiResponse.ok("Drive applications fetched", applicationService.getByDrive(driveId, status)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPANY', 'INTERNAL')")
    public ResponseEntity<ApiResponse<Application>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Application status updated",
                applicationService.updateStatus(id, request)
        ));
    }

    @PatchMapping("/{id}/withdraw")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<ApiResponse<Application>> withdraw(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Application withdrawn", applicationService.withdraw(id)));
    }

    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPANY', 'INTERNAL')")
    public ResponseEntity<ApiResponse<ApplicationStatsResponse>> getStats() {
        return ResponseEntity.ok(ApiResponse.ok("Application statistics fetched", applicationService.getStats()));
    }
}
