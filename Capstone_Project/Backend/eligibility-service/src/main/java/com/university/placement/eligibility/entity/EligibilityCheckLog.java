package com.university.placement.eligibility.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "eligibility_check_logs")
public class EligibilityCheckLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "drive_id", nullable = false)
    private Long driveId;

    @Column(name = "student_cgpa", precision = 4, scale = 2)
    private BigDecimal studentCgpa;

    @Column(name = "required_min_cgpa", precision = 4, scale = 2)
    private BigDecimal requiredMinCgpa;

    @Column(name = "student_branch", length = 50)
    private String studentBranch;

    @Column(name = "allowed_branches", length = 255)
    private String allowedBranches;

    @Column(name = "student_backlogs")
    private Integer studentBacklogs;

    @Column(name = "max_allowed_backlogs")
    private Integer maxAllowedBacklogs;

    @Column(nullable = false)
    private boolean eligible;

    @Column(length = 500)
    private String reasons;

    @Column(name = "checked_at", nullable = false)
    private LocalDateTime checkedAt;

    @PrePersist
    protected void onCreate() {
        this.checkedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getDriveId() { return driveId; }
    public void setDriveId(Long driveId) { this.driveId = driveId; }
    public BigDecimal getStudentCgpa() { return studentCgpa; }
    public void setStudentCgpa(BigDecimal studentCgpa) { this.studentCgpa = studentCgpa; }
    public BigDecimal getRequiredMinCgpa() { return requiredMinCgpa; }
    public void setRequiredMinCgpa(BigDecimal requiredMinCgpa) { this.requiredMinCgpa = requiredMinCgpa; }
    public String getStudentBranch() { return studentBranch; }
    public void setStudentBranch(String studentBranch) { this.studentBranch = studentBranch; }
    public String getAllowedBranches() { return allowedBranches; }
    public void setAllowedBranches(String allowedBranches) { this.allowedBranches = allowedBranches; }
    public Integer getStudentBacklogs() { return studentBacklogs; }
    public void setStudentBacklogs(Integer studentBacklogs) { this.studentBacklogs = studentBacklogs; }
    public Integer getMaxAllowedBacklogs() { return maxAllowedBacklogs; }
    public void setMaxAllowedBacklogs(Integer maxAllowedBacklogs) { this.maxAllowedBacklogs = maxAllowedBacklogs; }
    public boolean isEligible() { return eligible; }
    public void setEligible(boolean eligible) { this.eligible = eligible; }
    public String getReasons() { return reasons; }
    public void setReasons(String reasons) { this.reasons = reasons; }
    public LocalDateTime getCheckedAt() { return checkedAt; }
    public void setCheckedAt(LocalDateTime checkedAt) { this.checkedAt = checkedAt; }
}
