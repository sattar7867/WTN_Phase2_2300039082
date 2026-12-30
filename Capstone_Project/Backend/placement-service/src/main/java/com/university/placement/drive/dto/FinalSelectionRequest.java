package com.university.placement.drive.dto;

import com.university.placement.drive.entity.FinalSelection;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class FinalSelectionRequest {

    @NotNull(message = "Drive ID is required")
    private Long driveId;

    @NotNull(message = "Student ID is required")
    private Long studentId;

    private Long applicationId;

    @DecimalMin(value = "0.0")
    private BigDecimal offeredPackageLpa;

    @NotNull(message = "Selection status is required (SELECTED, REJECTED, WAITLISTED)")
    private FinalSelection.SelectionStatus status;

    private String offerLetterUrl;

    private String remarks;

    public Long getDriveId() { return driveId; }
    public void setDriveId(Long driveId) { this.driveId = driveId; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getApplicationId() { return applicationId; }
    public void setApplicationId(Long applicationId) { this.applicationId = applicationId; }
    public BigDecimal getOfferedPackageLpa() { return offeredPackageLpa; }
    public void setOfferedPackageLpa(BigDecimal offeredPackageLpa) { this.offeredPackageLpa = offeredPackageLpa; }
    public FinalSelection.SelectionStatus getStatus() { return status; }
    public void setStatus(FinalSelection.SelectionStatus status) { this.status = status; }
    public String getOfferLetterUrl() { return offerLetterUrl; }
    public void setOfferLetterUrl(String offerLetterUrl) { this.offerLetterUrl = offerLetterUrl; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
