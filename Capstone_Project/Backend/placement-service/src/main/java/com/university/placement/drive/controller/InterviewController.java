package com.university.placement.drive.controller;

import com.university.placement.drive.dto.ApiResponse;
import com.university.placement.drive.dto.InterviewRequest;
import com.university.placement.drive.dto.InterviewResultUpdateRequest;
import com.university.placement.drive.entity.InterviewSchedule;
import com.university.placement.drive.service.InterviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interviews")
public class InterviewController {

    private final InterviewService interviewService;

    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('COMPANY', 'ADMIN')")
    public ResponseEntity<ApiResponse<InterviewSchedule>> scheduleInterview(@Valid @RequestBody InterviewRequest request) {
        InterviewSchedule scheduled = interviewService.scheduleInterview(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Interview scheduled successfully", scheduled));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<InterviewSchedule>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Interview fetched", interviewService.findById(id)));
    }

    @GetMapping("/drive/{driveId}")
    @PreAuthorize("hasAnyRole('COMPANY', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<InterviewSchedule>>> getByDrive(@PathVariable Long driveId) {
        return ResponseEntity.ok(ApiResponse.ok("Drive interviews fetched", interviewService.getByDrive(driveId)));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<InterviewSchedule>>> getByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(ApiResponse.ok("Student interviews fetched", interviewService.getByStudent(studentId)));
    }

    @PatchMapping("/{id}/result")
    @PreAuthorize("hasAnyRole('COMPANY', 'ADMIN')")
    public ResponseEntity<ApiResponse<InterviewSchedule>> updateResult(
            @PathVariable Long id,
            @Valid @RequestBody InterviewResultUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Interview result updated", interviewService.updateInterviewResult(id, request)));
    }
}
