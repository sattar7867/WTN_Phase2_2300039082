package com.university.placement.drive.service;

import com.university.placement.drive.client.ApplicationClient;
import com.university.placement.drive.client.CompanyClient;
import com.university.placement.drive.client.StudentClient;
import com.university.placement.drive.dto.AnalyticsDashboardResponse;
import com.university.placement.drive.dto.ApiResponse;
import com.university.placement.drive.entity.DriveStatus;
import com.university.placement.drive.entity.FinalSelection;
import com.university.placement.drive.entity.InterviewSchedule;
import com.university.placement.drive.repository.FinalSelectionRepository;
import com.university.placement.drive.repository.InterviewScheduleRepository;
import com.university.placement.drive.repository.PlacementDriveRepository;
import com.university.placement.drive.repository.TestResultRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class AnalyticsService {

    private static final Logger log = LoggerFactory.getLogger(AnalyticsService.class);

    private final PlacementDriveRepository driveRepository;
    private final TestResultRepository testResultRepository;
    private final InterviewScheduleRepository interviewRepository;
    private final FinalSelectionRepository selectionRepository;
    private final StudentClient studentClient;
    private final CompanyClient companyClient;
    private final ApplicationClient applicationClient;

    public AnalyticsService(PlacementDriveRepository driveRepository,
                            TestResultRepository testResultRepository,
                            InterviewScheduleRepository interviewRepository,
                            FinalSelectionRepository selectionRepository,
                            StudentClient studentClient,
                            CompanyClient companyClient,
                            ApplicationClient applicationClient) {
        this.driveRepository = driveRepository;
        this.testResultRepository = testResultRepository;
        this.interviewRepository = interviewRepository;
        this.selectionRepository = selectionRepository;
        this.studentClient = studentClient;
        this.companyClient = companyClient;
        this.applicationClient = applicationClient;
    }

    @SuppressWarnings("unchecked")
    public AnalyticsDashboardResponse getDashboardAnalytics() {
        AnalyticsDashboardResponse dashboard = new AnalyticsDashboardResponse();

        // Local drive, test, interview, and selection stats
        dashboard.setTotalDrives(driveRepository.count());
        dashboard.setOpenDrives(driveRepository.countByStatus(DriveStatus.OPEN));
        dashboard.setCompletedDrives(driveRepository.countByStatus(DriveStatus.COMPLETED));
        dashboard.setTotalTestsEvaluated(testResultRepository.count());
        dashboard.setTestsPassed(testResultRepository.countByPassed(true));
        dashboard.setTotalInterviewsScheduled(interviewRepository.count());
        dashboard.setInterviewsCompleted(interviewRepository.countByStatus(InterviewSchedule.InterviewStatus.COMPLETED));
        dashboard.setTotalFinalSelections(selectionRepository.countByStatus(FinalSelection.SelectionStatus.SELECTED));
        dashboard.setTotalWaitlisted(selectionRepository.countByStatus(FinalSelection.SelectionStatus.WAITLISTED));

        BigDecimal maxPkg = selectionRepository.getHighestOfferedPackage(FinalSelection.SelectionStatus.SELECTED);
        Double avgPkg = selectionRepository.getAverageOfferedPackage(FinalSelection.SelectionStatus.SELECTED);
        dashboard.setHighestPackageLpa(maxPkg == null ? BigDecimal.ZERO : maxPkg);
        dashboard.setAveragePackageLpa(avgPkg == null ? 0.0 : Math.round(avgPkg * 100.0) / 100.0);

        List<AnalyticsDashboardResponse.CompanySelectionStat> companyStats = new ArrayList<>();
        for (Object[] row : selectionRepository.getCompanySelectionStats(FinalSelection.SelectionStatus.SELECTED)) {
            String companyName = String.valueOf(row[0]);
            long count = ((Number) row[1]).longValue();
            double cAvg = row[2] == null ? 0.0 : Math.round(((Number) row[2]).doubleValue() * 100.0) / 100.0;
            BigDecimal cMax = row[3] == null ? BigDecimal.ZERO : new BigDecimal(String.valueOf(row[3]));
            companyStats.add(new AnalyticsDashboardResponse.CompanySelectionStat(companyName, count, cAvg, cMax));
        }
        dashboard.setCompanyWiseSelections(companyStats);

        // Fetch StudentService stats
        try {
            ApiResponse<Map<String, Object>> sRes = studentClient.getStudentStats();
            if (sRes != null && sRes.getData() != null) {
                Map<String, Object> s = sRes.getData();
                dashboard.setTotalStudents(toLong(s.get("totalStudents")));
                dashboard.setPlacedStudents(toLong(s.get("placedStudents")));
                dashboard.setUnplacedStudents(toLong(s.get("unplacedStudents")));
                dashboard.setPlacementPercentage(toDouble(s.get("placementPercentage")));
                dashboard.setAverageCgpa(toDouble(s.get("averageCgpa")));
                Object branchStats = s.get("branchWiseStats");
                if (branchStats instanceof List<?> list) {
                    dashboard.setBranchWiseStats((List<Map<String, Object>>) list);
                }
            }
        } catch (Exception ex) {
            log.warn("Could not fetch student stats for dashboard: {}", ex.getMessage());
        }

        // Fetch CompanyService stats
        try {
            ApiResponse<Map<String, Object>> cRes = companyClient.getCompanyStats();
            if (cRes != null && cRes.getData() != null) {
                Map<String, Object> c = cRes.getData();
                dashboard.setTotalCompanies(toLong(c.get("totalCompanies")));
                dashboard.setApprovedCompanies(toLong(c.get("approvedCompanies")));
            }
        } catch (Exception ex) {
            log.warn("Could not fetch company stats for dashboard: {}", ex.getMessage());
        }

        // Fetch ApplicationService stats
        try {
            ApiResponse<Map<String, Object>> aRes = applicationClient.getApplicationStats();
            if (aRes != null && aRes.getData() != null) {
                Map<String, Object> a = aRes.getData();
                dashboard.setTotalApplications(toLong(a.get("totalApplications")));
                Object statusMap = a.get("statusBreakdown");
                if (statusMap instanceof Map<?, ?> m) {
                    Map<String, Long> breakdown = new LinkedHashMap<>();
                    m.forEach((k, v) -> breakdown.put(String.valueOf(k), toLong(v)));
                    dashboard.setApplicationStatusBreakdown(breakdown);
                }
            }
        } catch (Exception ex) {
            log.warn("Could not fetch application stats for dashboard: {}", ex.getMessage());
        }

        return dashboard;
    }

    private long toLong(Object val) {
        return val instanceof Number n ? n.longValue() : 0L;
    }

    private double toDouble(Object val) {
        return val instanceof Number n ? n.doubleValue() : 0.0;
    }
}
