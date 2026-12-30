package com.university.placement.drive.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class AnalyticsDashboardResponse {

    private long totalStudents;
    private long placedStudents;
    private long unplacedStudents;
    private double placementPercentage;
    private double averageCgpa;
    private BigDecimal highestPackageLpa;
    private double averagePackageLpa;

    private long totalCompanies;
    private long approvedCompanies;

    private long totalDrives;
    private long openDrives;
    private long completedDrives;

    private long totalApplications;
    private Map<String, Long> applicationStatusBreakdown;

    private long totalTestsEvaluated;
    private long testsPassed;
    private long totalInterviewsScheduled;
    private long interviewsCompleted;
    private long totalFinalSelections;
    private long totalWaitlisted;

    private List<Map<String, Object>> branchWiseStats;
    private List<CompanySelectionStat> companyWiseSelections;

    public static class CompanySelectionStat {
        private String companyName;
        private long selectedCount;
        private double averagePackageLpa;
        private BigDecimal highestPackageLpa;

        public CompanySelectionStat() {}
        public CompanySelectionStat(String companyName, long selectedCount, double averagePackageLpa, BigDecimal highestPackageLpa) {
            this.companyName = companyName;
            this.selectedCount = selectedCount;
            this.averagePackageLpa = averagePackageLpa;
            this.highestPackageLpa = highestPackageLpa;
        }

        public String getCompanyName() { return companyName; }
        public void setCompanyName(String companyName) { this.companyName = companyName; }
        public long getSelectedCount() { return selectedCount; }
        public void setSelectedCount(long selectedCount) { this.selectedCount = selectedCount; }
        public double getAveragePackageLpa() { return averagePackageLpa; }
        public void setAveragePackageLpa(double averagePackageLpa) { this.averagePackageLpa = averagePackageLpa; }
        public BigDecimal getHighestPackageLpa() { return highestPackageLpa; }
        public void setHighestPackageLpa(BigDecimal highestPackageLpa) { this.highestPackageLpa = highestPackageLpa; }
    }

    public long getTotalStudents() { return totalStudents; }
    public void setTotalStudents(long totalStudents) { this.totalStudents = totalStudents; }
    public long getPlacedStudents() { return placedStudents; }
    public void setPlacedStudents(long placedStudents) { this.placedStudents = placedStudents; }
    public long getUnplacedStudents() { return unplacedStudents; }
    public void setUnplacedStudents(long unplacedStudents) { this.unplacedStudents = unplacedStudents; }
    public double getPlacementPercentage() { return placementPercentage; }
    public void setPlacementPercentage(double placementPercentage) { this.placementPercentage = placementPercentage; }
    public double getAverageCgpa() { return averageCgpa; }
    public void setAverageCgpa(double averageCgpa) { this.averageCgpa = averageCgpa; }
    public BigDecimal getHighestPackageLpa() { return highestPackageLpa; }
    public void setHighestPackageLpa(BigDecimal highestPackageLpa) { this.highestPackageLpa = highestPackageLpa; }
    public double getAveragePackageLpa() { return averagePackageLpa; }
    public void setAveragePackageLpa(double averagePackageLpa) { this.averagePackageLpa = averagePackageLpa; }
    public long getTotalCompanies() { return totalCompanies; }
    public void setTotalCompanies(long totalCompanies) { this.totalCompanies = totalCompanies; }
    public long getApprovedCompanies() { return approvedCompanies; }
    public void setApprovedCompanies(long approvedCompanies) { this.approvedCompanies = approvedCompanies; }
    public long getTotalDrives() { return totalDrives; }
    public void setTotalDrives(long totalDrives) { this.totalDrives = totalDrives; }
    public long getOpenDrives() { return openDrives; }
    public void setOpenDrives(long openDrives) { this.openDrives = openDrives; }
    public long getCompletedDrives() { return completedDrives; }
    public void setCompletedDrives(long completedDrives) { this.completedDrives = completedDrives; }
    public long getTotalApplications() { return totalApplications; }
    public void setTotalApplications(long totalApplications) { this.totalApplications = totalApplications; }
    public Map<String, Long> getApplicationStatusBreakdown() { return applicationStatusBreakdown; }
    public void setApplicationStatusBreakdown(Map<String, Long> applicationStatusBreakdown) { this.applicationStatusBreakdown = applicationStatusBreakdown; }
    public long getTotalTestsEvaluated() { return totalTestsEvaluated; }
    public void setTotalTestsEvaluated(long totalTestsEvaluated) { this.totalTestsEvaluated = totalTestsEvaluated; }
    public long getTestsPassed() { return testsPassed; }
    public void setTestsPassed(long testsPassed) { this.testsPassed = testsPassed; }
    public long getTotalInterviewsScheduled() { return totalInterviewsScheduled; }
    public void setTotalInterviewsScheduled(long totalInterviewsScheduled) { this.totalInterviewsScheduled = totalInterviewsScheduled; }
    public long getInterviewsCompleted() { return interviewsCompleted; }
    public void setInterviewsCompleted(long interviewsCompleted) { this.interviewsCompleted = interviewsCompleted; }
    public long getTotalFinalSelections() { return totalFinalSelections; }
    public void setTotalFinalSelections(long totalFinalSelections) { this.totalFinalSelections = totalFinalSelections; }
    public long getTotalWaitlisted() { return totalWaitlisted; }
    public void setTotalWaitlisted(long totalWaitlisted) { this.totalWaitlisted = totalWaitlisted; }
    public List<Map<String, Object>> getBranchWiseStats() { return branchWiseStats; }
    public void setBranchWiseStats(List<Map<String, Object>> branchWiseStats) { this.branchWiseStats = branchWiseStats; }
    public List<CompanySelectionStat> getCompanyWiseSelections() { return companyWiseSelections; }
    public void setCompanyWiseSelections(List<CompanySelectionStat> companyWiseSelections) { this.companyWiseSelections = companyWiseSelections; }
}
