package com.university.placement.student.dto;

import java.math.BigDecimal;
import java.util.List;

public class StudentStatsResponse {

    private long totalStudents;
    private long placedStudents;
    private long unplacedStudents;
    private double placementPercentage;
    private double averageCgpa;
    private BigDecimal highestPackageLpa;
    private double averagePackageLpa;
    private List<BranchStat> branchWiseStats;

    public static class BranchStat {
        private String branch;
        private long total;
        private long placed;
        private double placementPercentage;

        public BranchStat() {}

        public BranchStat(String branch, long total, long placed) {
            this.branch = branch;
            this.total = total;
            this.placed = placed;
            this.placementPercentage = total == 0 ? 0.0 : Math.round((placed * 10000.0) / total) / 100.0;
        }

        public String getBranch() { return branch; }
        public void setBranch(String branch) { this.branch = branch; }
        public long getTotal() { return total; }
        public void setTotal(long total) { this.total = total; }
        public long getPlaced() { return placed; }
        public void setPlaced(long placed) { this.placed = placed; }
        public double getPlacementPercentage() { return placementPercentage; }
        public void setPlacementPercentage(double placementPercentage) { this.placementPercentage = placementPercentage; }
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
    public List<BranchStat> getBranchWiseStats() { return branchWiseStats; }
    public void setBranchWiseStats(List<BranchStat> branchWiseStats) { this.branchWiseStats = branchWiseStats; }
}
