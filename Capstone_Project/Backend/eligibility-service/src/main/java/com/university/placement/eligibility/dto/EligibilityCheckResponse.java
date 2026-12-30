package com.university.placement.eligibility.dto;

import java.math.BigDecimal;
import java.util.List;

public class EligibilityCheckResponse {

    private Long studentId;
    private String studentName;
    private String rollNumber;
    private Long driveId;
    private String companyName;
    private String driveTitle;

    private boolean eligible;
    private boolean cgpaMet;
    private boolean branchMet;
    private boolean backlogsMet;
    private boolean driveOpen;

    private BigDecimal studentCgpa;
    private BigDecimal requiredMinCgpa;
    private String studentBranch;
    private List<String> allowedBranches;
    private Integer studentBacklogs;
    private Integer maxAllowedBacklogs;
    private List<String> reasons;

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getRollNumber() { return rollNumber; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }
    public Long getDriveId() { return driveId; }
    public void setDriveId(Long driveId) { this.driveId = driveId; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getDriveTitle() { return driveTitle; }
    public void setDriveTitle(String driveTitle) { this.driveTitle = driveTitle; }
    public boolean isEligible() { return eligible; }
    public void setEligible(boolean eligible) { this.eligible = eligible; }
    public boolean isCgpaMet() { return cgpaMet; }
    public void setCgpaMet(boolean cgpaMet) { this.cgpaMet = cgpaMet; }
    public boolean isBranchMet() { return branchMet; }
    public void setBranchMet(boolean branchMet) { this.branchMet = branchMet; }
    public boolean isBacklogsMet() { return backlogsMet; }
    public void setBacklogsMet(boolean backlogsMet) { this.backlogsMet = backlogsMet; }
    public boolean isDriveOpen() { return driveOpen; }
    public void setDriveOpen(boolean driveOpen) { this.driveOpen = driveOpen; }
    public BigDecimal getStudentCgpa() { return studentCgpa; }
    public void setStudentCgpa(BigDecimal studentCgpa) { this.studentCgpa = studentCgpa; }
    public BigDecimal getRequiredMinCgpa() { return requiredMinCgpa; }
    public void setRequiredMinCgpa(BigDecimal requiredMinCgpa) { this.requiredMinCgpa = requiredMinCgpa; }
    public String getStudentBranch() { return studentBranch; }
    public void setStudentBranch(String studentBranch) { this.studentBranch = studentBranch; }
    public List<String> getAllowedBranches() { return allowedBranches; }
    public void setAllowedBranches(List<String> allowedBranches) { this.allowedBranches = allowedBranches; }
    public Integer getStudentBacklogs() { return studentBacklogs; }
    public void setStudentBacklogs(Integer studentBacklogs) { this.studentBacklogs = studentBacklogs; }
    public Integer getMaxAllowedBacklogs() { return maxAllowedBacklogs; }
    public void setMaxAllowedBacklogs(Integer maxAllowedBacklogs) { this.maxAllowedBacklogs = maxAllowedBacklogs; }
    public List<String> getReasons() { return reasons; }
    public void setReasons(List<String> reasons) { this.reasons = reasons; }
}
