package com.university.placement.company.dto;

import com.university.placement.company.entity.Company;
import com.university.placement.company.entity.VerificationStatus;
import java.time.LocalDateTime;

public class CompanyResponse {

    private Long id;
    private Long userId;
    private String companyName;
    private String industry;
    private String website;
    private String headquarters;
    private String description;
    private String hrName;
    private String hrEmail;
    private String hrPhone;
    private VerificationStatus verificationStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static CompanyResponse fromEntity(Company c) {
        CompanyResponse dto = new CompanyResponse();
        dto.setId(c.getId());
        dto.setUserId(c.getUserId());
        dto.setCompanyName(c.getCompanyName());
        dto.setIndustry(c.getIndustry());
        dto.setWebsite(c.getWebsite());
        dto.setHeadquarters(c.getHeadquarters());
        dto.setDescription(c.getDescription());
        dto.setHrName(c.getHrName());
        dto.setHrEmail(c.getHrEmail());
        dto.setHrPhone(c.getHrPhone());
        dto.setVerificationStatus(c.getVerificationStatus());
        dto.setCreatedAt(c.getCreatedAt());
        dto.setUpdatedAt(c.getUpdatedAt());
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getIndustry() { return industry; }
    public void setIndustry(String industry) { this.industry = industry; }
    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }
    public String getHeadquarters() { return headquarters; }
    public void setHeadquarters(String headquarters) { this.headquarters = headquarters; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getHrName() { return hrName; }
    public void setHrName(String hrName) { this.hrName = hrName; }
    public String getHrEmail() { return hrEmail; }
    public void setHrEmail(String hrEmail) { this.hrEmail = hrEmail; }
    public String getHrPhone() { return hrPhone; }
    public void setHrPhone(String hrPhone) { this.hrPhone = hrPhone; }
    public VerificationStatus getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(VerificationStatus verificationStatus) { this.verificationStatus = verificationStatus; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
