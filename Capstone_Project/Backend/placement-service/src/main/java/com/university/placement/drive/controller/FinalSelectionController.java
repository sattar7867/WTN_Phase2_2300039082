package com.university.placement.drive.controller;

import com.university.placement.drive.dto.ApiResponse;
import com.university.placement.drive.dto.FinalSelectionRequest;
import com.university.placement.drive.entity.FinalSelection;
import com.university.placement.drive.service.FinalSelectionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/selections")
public class FinalSelectionController {

    private final FinalSelectionService selectionService;

    public FinalSelectionController(FinalSelectionService selectionService) {
        this.selectionService = selectionService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('COMPANY', 'ADMIN')")
    public ResponseEntity<ApiResponse<FinalSelection>> recordSelection(@Valid @RequestBody FinalSelectionRequest request) {
        FinalSelection saved = selectionService.recordSelection(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Final selection decision recorded", saved));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('COMPANY', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<FinalSelection>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok("Selections fetched", selectionService.getAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FinalSelection>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Selection fetched", selectionService.getById(id)));
    }

    @GetMapping("/drive/{driveId}")
    @PreAuthorize("hasAnyRole('COMPANY', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<FinalSelection>>> getByDrive(@PathVariable Long driveId) {
        return ResponseEntity.ok(ApiResponse.ok("Drive selections fetched", selectionService.getByDrive(driveId)));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<FinalSelection>>> getByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(ApiResponse.ok("Student selections fetched", selectionService.getByStudent(studentId)));
    }
}
