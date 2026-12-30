package com.university.placement.company.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CompanyRequest {

    private Long userId;

    @NotBlank(message = "Company name is required")
    @Size(min = 2, max = 150)
    private String companyName;

    @NotBlank(message = "Industry is required")
    @Size(max = 100)
    private String industry;

    @Size(max = 255)
    private String website;

    @Size(max = 150)
    private String headquarters;

    private String description;

    @NotBlank(message = "HR contact name is required")
    @Size(max = 120)
    private String hrName;

    @NotBlank(message = "HR email is required")
    @Email(message = "Invalid HR email format")
    @Size(max = 150)
    private String hrEmail;

    @Pattern(regexp = "^$|^[0-9+\\-\\s]{7,20}$", message = "Invalid HR phone format")
    private String hrPhone;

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
}
