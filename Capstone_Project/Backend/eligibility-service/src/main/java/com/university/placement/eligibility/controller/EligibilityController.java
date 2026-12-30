package com.university.placement.eligibility.controller;

import com.university.placement.eligibility.dto.ApiResponse;
import com.university.placement.eligibility.dto.EligibilityCheckResponse;
import com.university.placement.eligibility.entity.EligibilityCheckLog;
import com.university.placement.eligibility.service.EligibilityService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/eligibility")
public class EligibilityController {

    private final EligibilityService eligibilityService;

    public EligibilityController(EligibilityService eligibilityService) {
        this.eligibilityService = eligibilityService;
    }

    @GetMapping("/check")
    public ResponseEntity<ApiResponse<EligibilityCheckResponse>> checkEligibility(
            @RequestParam Long studentId,
            @RequestParam Long driveId) {
        EligibilityCheckResponse result = eligibilityService.checkEligibility(studentId, driveId);
        return ResponseEntity.ok(ApiResponse.ok(
                result.isEligible() ? "Student is eligible for this drive" : "Student is NOT eligible for this drive",
                result
        ));
    }

    @GetMapping("/drive/{driveId}/eligible-students")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPANY', 'INTERNAL')")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getEligibleStudentsForDrive(
            @PathVariable Long driveId) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Eligible students fetched successfully",
                eligibilityService.getEligibleStudentsForDrive(driveId)
        ));
    }

    @GetMapping("/student/{studentId}/eligible-drives")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getEligibleDrivesForStudent(
            @PathVariable Long studentId) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Eligible drives fetched successfully",
                eligibilityService.getEligibleDrivesForStudent(studentId)
        ));
    }

    @GetMapping("/logs")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPANY')")
    public ResponseEntity<ApiResponse<List<EligibilityCheckLog>>> getLogs(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long driveId) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Eligibility check logs fetched",
                eligibilityService.getLogs(studentId, driveId)
        ));
    }
}
