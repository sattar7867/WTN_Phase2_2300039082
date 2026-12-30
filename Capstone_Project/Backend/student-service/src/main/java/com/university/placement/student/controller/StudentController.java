package com.university.placement.student.controller;

import com.university.placement.student.dto.*;
import com.university.placement.student.entity.PlacementStatus;
import com.university.placement.student.security.UserPrincipal;
import com.university.placement.student.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<ApiResponse<StudentResponse>> createStudent(
            @Valid @RequestBody StudentRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        StudentResponse created = studentService.createStudent(request, principal);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Student profile created successfully", created));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPANY', 'INTERNAL')")
    public ResponseEntity<ApiResponse<List<StudentResponse>>> getAllStudents(
            @RequestParam(required = false) String branch,
            @RequestParam(required = false) BigDecimal minCgpa,
            @RequestParam(required = false) Integer maxBacklogs,
            @RequestParam(required = false) PlacementStatus placementStatus) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Students fetched successfully",
                studentService.getAllStudents(branch, minCgpa, maxBacklogs, placementStatus)
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StudentResponse>> getStudentById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Student fetched successfully", studentService.getStudentById(id)));
    }

    @GetMapping("/roll/{rollNumber}")
    public ResponseEntity<ApiResponse<StudentResponse>> getStudentByRollNumber(@PathVariable String rollNumber) {
        return ResponseEntity.ok(ApiResponse.ok("Student fetched successfully", studentService.getStudentByRollNumber(rollNumber)));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<StudentResponse>> getStudentByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.ok("Student fetched successfully", studentService.getStudentByUserId(userId)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<ApiResponse<StudentResponse>> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody StudentRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Student profile updated successfully",
                studentService.updateStudent(id, request, principal)
        ));
    }

    @PatchMapping("/{id}/academics")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<ApiResponse<StudentResponse>> updateAcademics(
            @PathVariable Long id,
            @Valid @RequestBody AcademicUpdateRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Academic details updated successfully",
                studentService.updateAcademics(id, request, principal)
        ));
    }

    @PatchMapping("/{id}/placement-status")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPANY', 'INTERNAL')")
    public ResponseEntity<ApiResponse<StudentResponse>> updatePlacementStatus(
            @PathVariable Long id,
            @Valid @RequestBody PlacementStatusUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Placement status updated successfully",
                studentService.updatePlacementStatus(id, request)
        ));
    }

    @GetMapping("/eligible")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPANY', 'INTERNAL')")
    public ResponseEntity<ApiResponse<List<StudentResponse>>> filterEligibleStudents(
            @RequestParam(required = false) BigDecimal minCgpa,
            @RequestParam(required = false) List<String> branches,
            @RequestParam(required = false) Integer maxBacklogs) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Eligible students fetched successfully",
                studentService.filterEligibleStudents(minCgpa, branches, maxBacklogs)
        ));
    }

    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPANY', 'INTERNAL')")
    public ResponseEntity<ApiResponse<StudentStatsResponse>> getStudentStats() {
        return ResponseEntity.ok(ApiResponse.ok(
                "Student statistics fetched successfully",
                studentService.getStudentStats()
        ));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.ok(ApiResponse.ok("Student deleted successfully", null));
    }
}
