package com.university.placement.company.service;

import com.university.placement.company.dto.CompanyRequest;
import com.university.placement.company.dto.CompanyResponse;
import com.university.placement.company.dto.CompanyStatsResponse;
import com.university.placement.company.entity.Company;
import com.university.placement.company.entity.VerificationStatus;
import com.university.placement.company.exception.DuplicateResourceException;
import com.university.placement.company.exception.ResourceNotFoundException;
import com.university.placement.company.repository.CompanyRepository;
import com.university.placement.company.security.UserPrincipal;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CompanyService {

    private final CompanyRepository companyRepository;

    public CompanyService(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    public CompanyResponse registerCompany(CompanyRequest request, UserPrincipal principal) {
        String name = request.getCompanyName().trim();
        String hrEmail = request.getHrEmail().trim().toLowerCase();

        if (companyRepository.existsByCompanyNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Company already registered with name: " + name);
        }
        if (companyRepository.existsByHrEmailIgnoreCase(hrEmail)) {
            throw new DuplicateResourceException("Company already registered with HR email: " + hrEmail);
        }

        Long targetUserId = request.getUserId();
        if (targetUserId == null && principal != null && "COMPANY".equalsIgnoreCase(principal.getRole())) {
            targetUserId = principal.getUserId();
        }
        if (targetUserId != null && companyRepository.existsByUserId(targetUserId)) {
            throw new DuplicateResourceException("Company profile already exists for userId: " + targetUserId);
        }

        Company company = new Company();
        company.setUserId(targetUserId);
        company.setCompanyName(name);
        company.setIndustry(request.getIndustry().trim());
        company.setWebsite(request.getWebsite());
        company.setHeadquarters(request.getHeadquarters());
        company.setDescription(request.getDescription());
        company.setHrName(request.getHrName().trim());
        company.setHrEmail(hrEmail);
        company.setHrPhone(request.getHrPhone());
        // Admin-created companies are auto-approved; self-registered companies start PENDING
        company.setVerificationStatus(principal != null && principal.isAdmin()
                ? VerificationStatus.APPROVED
                : VerificationStatus.PENDING);

        return CompanyResponse.fromEntity(companyRepository.save(company));
    }

    @Transactional(readOnly = true)
    public List<CompanyResponse> getAllCompanies(String industry, VerificationStatus status) {
        String cleanIndustry = (industry == null || industry.isBlank()) ? null : industry.trim();
        return companyRepository.searchCompanies(cleanIndustry, status)
                .stream()
                .map(CompanyResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public CompanyResponse getCompanyById(Long id) {
        return CompanyResponse.fromEntity(findById(id));
    }

    @Transactional(readOnly = true)
    public CompanyResponse getCompanyByUserId(Long userId) {
        Company company = companyRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found for userId: " + userId));
        return CompanyResponse.fromEntity(company);
    }

    public CompanyResponse updateCompany(Long id, CompanyRequest request, UserPrincipal principal) {
        Company company = findById(id);
        verifyOwnerOrAdmin(company, principal);

        String name = request.getCompanyName().trim();
        String hrEmail = request.getHrEmail().trim().toLowerCase();

        if (!company.getCompanyName().equalsIgnoreCase(name)
                && companyRepository.existsByCompanyNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Company name already taken: " + name);
        }
        if (!company.getHrEmail().equalsIgnoreCase(hrEmail)
                && companyRepository.existsByHrEmailIgnoreCase(hrEmail)) {
            throw new DuplicateResourceException("HR email already in use: " + hrEmail);
        }

        company.setCompanyName(name);
        company.setIndustry(request.getIndustry().trim());
        company.setWebsite(request.getWebsite());
        company.setHeadquarters(request.getHeadquarters());
        company.setDescription(request.getDescription());
        company.setHrName(request.getHrName().trim());
        company.setHrEmail(hrEmail);
        company.setHrPhone(request.getHrPhone());

        return CompanyResponse.fromEntity(companyRepository.save(company));
    }

    public CompanyResponse updateVerificationStatus(Long id, VerificationStatus status) {
        Company company = findById(id);
        company.setVerificationStatus(status);
        return CompanyResponse.fromEntity(companyRepository.save(company));
    }

    public void deleteCompany(Long id) {
        companyRepository.delete(findById(id));
    }

    @Transactional(readOnly = true)
    public CompanyStatsResponse getStats() {
        return new CompanyStatsResponse(
                companyRepository.count(),
                companyRepository.countByVerificationStatus(VerificationStatus.APPROVED),
                companyRepository.countByVerificationStatus(VerificationStatus.PENDING),
                companyRepository.countByVerificationStatus(VerificationStatus.REJECTED)
        );
    }

    private Company findById(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));
    }

    private void verifyOwnerOrAdmin(Company company, UserPrincipal principal) {
        if (principal == null || principal.isAdmin()) {
            return;
        }
        boolean ownsByUserId = company.getUserId() != null && company.getUserId().equals(principal.getUserId());
        boolean ownsByEmail = company.getHrEmail().equalsIgnoreCase(principal.getEmail());
        if (!ownsByUserId && !ownsByEmail) {
            throw new AccessDeniedException("You are not authorized to modify this company profile");
        }
    }
}
