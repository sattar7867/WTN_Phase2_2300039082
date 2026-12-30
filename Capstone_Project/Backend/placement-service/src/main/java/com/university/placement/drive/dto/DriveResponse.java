package com.university.placement.drive.dto;

import com.university.placement.drive.entity.DriveStatus;
import com.university.placement.drive.entity.PlacementDrive;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

public class DriveResponse {

    private Long id;
    private Long companyId;
    private String companyName;
    private String title;
    private String jobRole;
    private String description;
    private BigDecimal packageLpa;
    private String location;
    private BigDecimal minCgpa;
    private List<String> allowedBranches;
    private Integer maxBacklogs;
    private LocalDate applicationDeadline;
    private LocalDate driveDate;
    private Integer openings;
    private DriveStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DriveResponse fromEntity(PlacementDrive d) {
        DriveResponse r = new DriveResponse();
        r.setId(d.getId());
        r.setCompanyId(d.getCompanyId());
        r.setCompanyName(d.getCompanyName());
        r.setTitle(d.getTitle());
        r.setJobRole(d.getJobRole());
        r.setDescription(d.getDescription());
        r.setPackageLpa(d.getPackageLpa());
        r.setLocation(d.getLocation());
        r.setMinCgpa(d.getMinCgpa());
        r.setAllowedBranches(Arrays.stream(d.getAllowedBranches().split(","))
                .map(String::trim)
                .map(String::toUpperCase)
                .filter(s -> !s.isBlank())
                .toList());
        r.setMaxBacklogs(d.getMaxBacklogs());
        r.setApplicationDeadline(d.getApplicationDeadline());
        r.setDriveDate(d.getDriveDate());
        r.setOpenings(d.getOpenings());
        r.setStatus(d.getStatus());
        r.setCreatedAt(d.getCreatedAt());
        r.setUpdatedAt(d.getUpdatedAt());
        return r;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCompanyId() { return companyId; }
    public void setCompanyId(Long companyId) { this.companyId = companyId; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getJobRole() { return jobRole; }
    public void setJobRole(String jobRole) { this.jobRole = jobRole; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getPackageLpa() { return packageLpa; }
    public void setPackageLpa(BigDecimal packageLpa) { this.packageLpa = packageLpa; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public BigDecimal getMinCgpa() { return minCgpa; }
    public void setMinCgpa(BigDecimal minCgpa) { this.minCgpa = minCgpa; }
    public List<String> getAllowedBranches() { return allowedBranches; }
    public void setAllowedBranches(List<String> allowedBranches) { this.allowedBranches = allowedBranches; }
    public Integer getMaxBacklogs() { return maxBacklogs; }
    public void setMaxBacklogs(Integer maxBacklogs) { this.maxBacklogs = maxBacklogs; }
    public LocalDate getApplicationDeadline() { return applicationDeadline; }
    public void setApplicationDeadline(LocalDate applicationDeadline) { this.applicationDeadline = applicationDeadline; }
    public LocalDate getDriveDate() { return driveDate; }
    public void setDriveDate(LocalDate driveDate) { this.driveDate = driveDate; }
    public Integer getOpenings() { return openings; }
    public void setOpenings(Integer openings) { this.openings = openings; }
    public DriveStatus getStatus() { return status; }
    public void setStatus(DriveStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
