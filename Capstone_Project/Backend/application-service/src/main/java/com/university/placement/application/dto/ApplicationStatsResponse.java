package com.university.placement.application.dto;

import java.util.Map;

public class ApplicationStatsResponse {
    private long totalApplications;
    private Map<String, Long> statusBreakdown;

    public ApplicationStatsResponse() {}
    public ApplicationStatsResponse(long totalApplications, Map<String, Long> statusBreakdown) {
        this.totalApplications = totalApplications;
        this.statusBreakdown = statusBreakdown;
    }

    public long getTotalApplications() { return totalApplications; }
    public void setTotalApplications(long totalApplications) { this.totalApplications = totalApplications; }
    public Map<String, Long> getStatusBreakdown() { return statusBreakdown; }
    public void setStatusBreakdown(Map<String, Long> statusBreakdown) { this.statusBreakdown = statusBreakdown; }
}
