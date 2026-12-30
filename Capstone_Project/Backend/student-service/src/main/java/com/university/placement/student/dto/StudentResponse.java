package com.university.placement.student.dto;

import com.university.placement.student.entity.PlacementStatus;
import com.university.placement.student.entity.Student;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class StudentResponse {

    private Long id;
    private Long userId;
    private String rollNumber;
    private String fullName;
    private String email;
    private String phone;
    private String branch;
    private Integer semester;
    private Integer graduationYear;
    private BigDecimal cgpa;
    private BigDecimal tenthPercentage;
    private BigDecimal twelfthPercentage;
    private Integer activeBacklogs;
    private String skills;
    private String resumeUrl;
    private PlacementStatus placementStatus;
    private String placedCompany;
    private BigDecimal offeredPackageLpa;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static StudentResponse fromEntity(Student student) {
        StudentResponse dto = new StudentResponse();
        dto.setId(student.getId());
        dto.setUserId(student.getUserId());
        dto.setRollNumber(student.getRollNumber());
        dto.setFullName(student.getFullName());
        dto.setEmail(student.getEmail());
        dto.setPhone(student.getPhone());
        dto.setBranch(student.getBranch());
        dto.setSemester(student.getSemester());
        dto.setGraduationYear(student.getGraduationYear());
        dto.setCgpa(student.getCgpa());
        dto.setTenthPercentage(student.getTenthPercentage());
        dto.setTwelfthPercentage(student.getTwelfthPercentage());
        dto.setActiveBacklogs(student.getActiveBacklogs());
        dto.setSkills(student.getSkills());
        dto.setResumeUrl(student.getResumeUrl());
        dto.setPlacementStatus(student.getPlacementStatus());
        dto.setPlacedCompany(student.getPlacedCompany());
        dto.setOfferedPackageLpa(student.getOfferedPackageLpa());
        dto.setCreatedAt(student.getCreatedAt());
        dto.setUpdatedAt(student.getUpdatedAt());
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getRollNumber() { return rollNumber; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }
    public Integer getSemester() { return semester; }
    public void setSemester(Integer semester) { this.semester = semester; }
    public Integer getGraduationYear() { return graduationYear; }
    public void setGraduationYear(Integer graduationYear) { this.graduationYear = graduationYear; }
    public BigDecimal getCgpa() { return cgpa; }
    public void setCgpa(BigDecimal cgpa) { this.cgpa = cgpa; }
    public BigDecimal getTenthPercentage() { return tenthPercentage; }
    public void setTenthPercentage(BigDecimal tenthPercentage) { this.tenthPercentage = tenthPercentage; }
    public BigDecimal getTwelfthPercentage() { return twelfthPercentage; }
    public void setTwelfthPercentage(BigDecimal twelfthPercentage) { this.twelfthPercentage = twelfthPercentage; }
    public Integer getActiveBacklogs() { return activeBacklogs; }
    public void setActiveBacklogs(Integer activeBacklogs) { this.activeBacklogs = activeBacklogs; }
    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }
    public String getResumeUrl() { return resumeUrl; }
    public void setResumeUrl(String resumeUrl) { this.resumeUrl = resumeUrl; }
    public PlacementStatus getPlacementStatus() { return placementStatus; }
    public void setPlacementStatus(PlacementStatus placementStatus) { this.placementStatus = placementStatus; }
    public String getPlacedCompany() { return placedCompany; }
    public void setPlacedCompany(String placedCompany) { this.placedCompany = placedCompany; }
    public BigDecimal getOfferedPackageLpa() { return offeredPackageLpa; }
    public void setOfferedPackageLpa(BigDecimal offeredPackageLpa) { this.offeredPackageLpa = offeredPackageLpa; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
