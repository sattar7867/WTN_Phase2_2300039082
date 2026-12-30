package com.university.placement.company.dto;

public class CompanyStatsResponse {
    private long totalCompanies;
    private long approvedCompanies;
    private long pendingCompanies;
    private long rejectedCompanies;

    public CompanyStatsResponse() {}

    public CompanyStatsResponse(long total, long approved, long pending, long rejected) {
        this.totalCompanies = total;
        this.approvedCompanies = approved;
        this.pendingCompanies = pending;
        this.rejectedCompanies = rejected;
    }

    public long getTotalCompanies() { return totalCompanies; }
    public void setTotalCompanies(long totalCompanies) { this.totalCompanies = totalCompanies; }
    public long getApprovedCompanies() { return approvedCompanies; }
    public void setApprovedCompanies(long approvedCompanies) { this.approvedCompanies = approvedCompanies; }
    public long getPendingCompanies() { return pendingCompanies; }
    public void setPendingCompanies(long pendingCompanies) { this.pendingCompanies = pendingCompanies; }
    public long getRejectedCompanies() { return rejectedCompanies; }
    public void setRejectedCompanies(long rejectedCompanies) { this.rejectedCompanies = rejectedCompanies; }
}
