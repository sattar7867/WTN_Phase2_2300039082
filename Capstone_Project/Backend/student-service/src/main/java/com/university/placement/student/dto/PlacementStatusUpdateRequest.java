package com.university.placement.student.dto;

import com.university.placement.student.entity.PlacementStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class PlacementStatusUpdateRequest {

    @NotNull(message = "Placement status is required")
    private PlacementStatus placementStatus;

    private String placedCompany;

    @DecimalMin(value = "0.0", message = "Offered package must be non-negative")
    private BigDecimal offeredPackageLpa;

    public PlacementStatus getPlacementStatus() { return placementStatus; }
    public void setPlacementStatus(PlacementStatus placementStatus) { this.placementStatus = placementStatus; }
    public String getPlacedCompany() { return placedCompany; }
    public void setPlacedCompany(String placedCompany) { this.placedCompany = placedCompany; }
    public BigDecimal getOfferedPackageLpa() { return offeredPackageLpa; }
    public void setOfferedPackageLpa(BigDecimal offeredPackageLpa) { this.offeredPackageLpa = offeredPackageLpa; }
}
