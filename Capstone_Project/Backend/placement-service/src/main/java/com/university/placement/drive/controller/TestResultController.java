package com.university.placement.drive.controller;

import com.university.placement.drive.dto.ApiResponse;
import com.university.placement.drive.dto.TestResultRequest;
import com.university.placement.drive.entity.TestResult;
import com.university.placement.drive.service.TestResultService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tests")
public class TestResultController {

    private final TestResultService testResultService;

    public TestResultController(TestResultService testResultService) {
        this.testResultService = testResultService;
    }

    @PostMapping("/results")
    @PreAuthorize("hasAnyRole('COMPANY', 'ADMIN')")
    public ResponseEntity<ApiResponse<TestResult>> recordResult(@Valid @RequestBody TestResultRequest request) {
        TestResult saved = testResultService.recordTestResult(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Test result recorded successfully", saved));
    }

    @GetMapping("/results/{id}")
    public ResponseEntity<ApiResponse<TestResult>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Test result fetched", testResultService.getById(id)));
    }

    @GetMapping("/results/drive/{driveId}")
    @PreAuthorize("hasAnyRole('COMPANY', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<TestResult>>> getByDrive(@PathVariable Long driveId) {
        return ResponseEntity.ok(ApiResponse.ok("Drive test results fetched", testResultService.getByDrive(driveId)));
    }

    @GetMapping("/results/student/{studentId}")
    public ResponseEntity<ApiResponse<List<TestResult>>> getByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(ApiResponse.ok("Student test results fetched", testResultService.getByStudent(studentId)));
    }

    @GetMapping("/results/application/{applicationId}")
    public ResponseEntity<ApiResponse<List<TestResult>>> getByApplication(@PathVariable Long applicationId) {
        return ResponseEntity.ok(ApiResponse.ok("Application test results fetched", testResultService.getByApplication(applicationId)));
    }
}
