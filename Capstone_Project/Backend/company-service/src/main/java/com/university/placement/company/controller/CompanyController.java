package com.university.placement.company.controller;

import com.university.placement.company.dto.ApiResponse;
import com.university.placement.company.dto.CompanyRequest;
import com.university.placement.company.dto.CompanyResponse;
import com.university.placement.company.dto.CompanyStatsResponse;
import com.university.placement.company.entity.VerificationStatus;
import com.university.placement.company.security.UserPrincipal;
import com.university.placement.company.service.CompanyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {

    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('COMPANY', 'ADMIN')")
    public ResponseEntity<ApiResponse<CompanyResponse>> registerCompany(
            @Valid @RequestBody CompanyRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        CompanyResponse created = companyService.registerCompany(request, principal);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Company registered successfully", created));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CompanyResponse>>> getAllCompanies(
            @RequestParam(required = false) String industry,
            @RequestParam(required = false) VerificationStatus status) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Companies fetched successfully",
                companyService.getAllCompanies(industry, status)
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CompanyResponse>> getCompanyById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Company fetched successfully", companyService.getCompanyById(id)));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<CompanyResponse>> getCompanyByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.ok("Company fetched successfully", companyService.getCompanyByUserId(userId)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('COMPANY', 'ADMIN')")
    public ResponseEntity<ApiResponse<CompanyResponse>> updateCompany(
            @PathVariable Long id,
            @Valid @RequestBody CompanyRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Company updated successfully",
                companyService.updateCompany(id, request, principal)
        ));
    }

    @PatchMapping("/{id}/verification-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CompanyResponse>> updateVerificationStatus(
            @PathVariable Long id,
            @RequestParam VerificationStatus status) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Company verification status updated",
                companyService.updateVerificationStatus(id, status)
        ));
    }

    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPANY', 'INTERNAL')")
    public ResponseEntity<ApiResponse<CompanyStatsResponse>> getStats() {
        return ResponseEntity.ok(ApiResponse.ok("Company statistics fetched", companyService.getStats()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteCompany(@PathVariable Long id) {
        companyService.deleteCompany(id);
        return ResponseEntity.ok(ApiResponse.ok("Company deleted successfully", null));
    }
}
