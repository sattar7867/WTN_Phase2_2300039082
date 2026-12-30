package com.university.placement.drive.dto;

import com.university.placement.drive.entity.TestType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class TestResultRequest {

    @NotNull(message = "Drive ID is required")
    private Long driveId;

    @NotNull(message = "Student ID is required")
    private Long studentId;

    private Long applicationId;

    @NotNull(message = "Test type is required (APTITUDE, TECHNICAL, CODING, GROUP_DISCUSSION)")
    private TestType testType;

    @NotNull(message = "Score is required")
    @DecimalMin(value = "0.0")
    private BigDecimal score;

    @NotNull(message = "Max score is required")
    @DecimalMin(value = "1.0")
    private BigDecimal maxScore;

    @NotNull(message = "Passing score is required")
    @DecimalMin(value = "0.0")
    private BigDecimal passingScore;

    private String remarks;

    public Long getDriveId() { return driveId; }
    public void setDriveId(Long driveId) { this.driveId = driveId; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getApplicationId() { return applicationId; }
    public void setApplicationId(Long applicationId) { this.applicationId = applicationId; }
    public TestType getTestType() { return testType; }
    public void setTestType(TestType testType) { this.testType = testType; }
    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }
    public BigDecimal getMaxScore() { return maxScore; }
    public void setMaxScore(BigDecimal maxScore) { this.maxScore = maxScore; }
    public BigDecimal getPassingScore() { return passingScore; }
    public void setPassingScore(BigDecimal passingScore) { this.passingScore = passingScore; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
