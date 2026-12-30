package com.university.placement.eligibility.service;

import com.university.placement.eligibility.client.PlacementClient;
import com.university.placement.eligibility.client.StudentClient;
import com.university.placement.eligibility.dto.ApiResponse;
import com.university.placement.eligibility.dto.EligibilityCheckResponse;
import com.university.placement.eligibility.entity.EligibilityCheckLog;
import com.university.placement.eligibility.repository.EligibilityCheckLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
@Transactional
public class EligibilityService {

    private final StudentClient studentClient;
    private final PlacementClient placementClient;
    private final EligibilityCheckLogRepository logRepository;

    public EligibilityService(StudentClient studentClient,
                              PlacementClient placementClient,
                              EligibilityCheckLogRepository logRepository) {
        this.studentClient = studentClient;
        this.placementClient = placementClient;
        this.logRepository = logRepository;
    }

    public EligibilityCheckResponse checkEligibility(Long studentId, Long driveId) {
        ApiResponse<Map<String, Object>> studentRes = studentClient.getStudentById(studentId);
        ApiResponse<Map<String, Object>> driveRes = placementClient.getDriveById(driveId);

        if (studentRes == null || studentRes.getData() == null) {
            throw new IllegalArgumentException("Student not found with id: " + studentId);
        }
        if (driveRes == null || driveRes.getData() == null) {
            throw new IllegalArgumentException("Placement drive not found with id: " + driveId);
        }

        EligibilityCheckResponse result = evaluate(studentRes.getData(), driveRes.getData());

        EligibilityCheckLog logEntry = new EligibilityCheckLog();
        logEntry.setStudentId(studentId);
        logEntry.setDriveId(driveId);
        logEntry.setStudentCgpa(result.getStudentCgpa());
        logEntry.setRequiredMinCgpa(result.getRequiredMinCgpa());
        logEntry.setStudentBranch(result.getStudentBranch());
        logEntry.setAllowedBranches(String.join(",", result.getAllowedBranches()));
        logEntry.setStudentBacklogs(result.getStudentBacklogs());
        logEntry.setMaxAllowedBacklogs(result.getMaxAllowedBacklogs());
        logEntry.setEligible(result.isEligible());
        logEntry.setReasons(String.join(" | ", result.getReasons()));
        logRepository.save(logEntry);

        return result;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getEligibleStudentsForDrive(Long driveId) {
        ApiResponse<Map<String, Object>> driveRes = placementClient.getDriveById(driveId);
        if (driveRes == null || driveRes.getData() == null) {
            throw new IllegalArgumentException("Placement drive not found with id: " + driveId);
        }
        Map<String, Object> drive = driveRes.getData();
        BigDecimal minCgpa = toBigDecimal(drive.get("minCgpa"));
        Integer maxBacklogs = toInteger(drive.get("maxBacklogs"));
        List<String> branches = toStringList(drive.get("allowedBranches"));

        ApiResponse<List<Map<String, Object>>> eligibleRes =
                studentClient.filterEligibleStudents(minCgpa, branches, maxBacklogs);
        return (eligibleRes != null && eligibleRes.getData() != null)
                ? eligibleRes.getData()
                : Collections.emptyList();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getEligibleDrivesForStudent(Long studentId) {
        ApiResponse<Map<String, Object>> studentRes = studentClient.getStudentById(studentId);
        if (studentRes == null || studentRes.getData() == null) {
            throw new IllegalArgumentException("Student not found with id: " + studentId);
        }
        Map<String, Object> student = studentRes.getData();

        ApiResponse<List<Map<String, Object>>> drivesRes = placementClient.getDrivesByStatus("OPEN");
        if (drivesRes == null || drivesRes.getData() == null) {
            return Collections.emptyList();
        }

        List<Map<String, Object>> eligibleDrives = new ArrayList<>();
        for (Map<String, Object> drive : drivesRes.getData()) {
            EligibilityCheckResponse evaluation = evaluate(student, drive);
            if (evaluation.isEligible()) {
                eligibleDrives.add(drive);
            }
        }
        return eligibleDrives;
    }

    @Transactional(readOnly = true)
    public List<EligibilityCheckLog> getLogs(Long studentId, Long driveId) {
        if (studentId != null && driveId != null) {
            return logRepository.findByStudentIdAndDriveIdOrderByCheckedAtDesc(studentId, driveId);
        } else if (studentId != null) {
            return logRepository.findByStudentIdOrderByCheckedAtDesc(studentId);
        } else if (driveId != null) {
            return logRepository.findByDriveIdOrderByCheckedAtDesc(driveId);
        }
        return logRepository.findAll();
    }

    private EligibilityCheckResponse evaluate(Map<String, Object> student, Map<String, Object> drive) {
        Long studentId = toLong(student.get("id"));
        Long driveId = toLong(drive.get("id"));
        BigDecimal studentCgpa = toBigDecimal(student.get("cgpa"));
        BigDecimal minCgpa = toBigDecimal(drive.get("minCgpa"));
        String studentBranch = String.valueOf(student.get("branch")).trim().toUpperCase();
        List<String> allowedBranches = toStringList(drive.get("allowedBranches"));
        Integer studentBacklogs = toInteger(student.get("activeBacklogs"));
        Integer maxBacklogs = toInteger(drive.get("maxBacklogs"));
        String driveStatus = String.valueOf(drive.get("status"));

        boolean cgpaMet = studentCgpa.compareTo(minCgpa) >= 0;
        boolean branchMet = allowedBranches.isEmpty()
                || allowedBranches.contains("ALL")
                || allowedBranches.contains(studentBranch);
        boolean backlogsMet = studentBacklogs <= maxBacklogs;
        boolean driveOpen = "OPEN".equalsIgnoreCase(driveStatus);

        List<String> reasons = new ArrayList<>();
        if (!cgpaMet) {
            reasons.add("CGPA " + studentCgpa + " is below required minimum " + minCgpa);
        }
        if (!branchMet) {
            reasons.add("Branch " + studentBranch + " is not in allowed branches " + allowedBranches);
        }
        if (!backlogsMet) {
            reasons.add("Active backlogs (" + studentBacklogs + ") exceed maximum allowed (" + maxBacklogs + ")");
        }
        if (!driveOpen) {
            reasons.add("Placement drive is not OPEN (current status: " + driveStatus + ")");
        }
        boolean eligible = cgpaMet && branchMet && backlogsMet && driveOpen;
        if (eligible) {
            reasons.add("Student meets all eligibility criteria");
        }

        EligibilityCheckResponse res = new EligibilityCheckResponse();
        res.setStudentId(studentId);
        res.setStudentName(String.valueOf(student.get("fullName")));
        res.setRollNumber(String.valueOf(student.get("rollNumber")));
        res.setDriveId(driveId);
        res.setCompanyName(String.valueOf(drive.get("companyName")));
        res.setDriveTitle(String.valueOf(drive.get("title")));
        res.setEligible(eligible);
        res.setCgpaMet(cgpaMet);
        res.setBranchMet(branchMet);
        res.setBacklogsMet(backlogsMet);
        res.setDriveOpen(driveOpen);
        res.setStudentCgpa(studentCgpa);
        res.setRequiredMinCgpa(minCgpa);
        res.setStudentBranch(studentBranch);
        res.setAllowedBranches(allowedBranches);
        res.setStudentBacklogs(studentBacklogs);
        res.setMaxAllowedBacklogs(maxBacklogs);
        res.setReasons(reasons);
        return res;
    }

    private BigDecimal toBigDecimal(Object val) {
        return val == null ? BigDecimal.ZERO : new BigDecimal(String.valueOf(val));
    }

    private Integer toInteger(Object val) {
        if (val instanceof Number n) return n.intValue();
        return val == null ? 0 : Integer.parseInt(String.valueOf(val));
    }

    private Long toLong(Object val) {
        if (val instanceof Number n) return n.longValue();
        return val == null ? null : Long.parseLong(String.valueOf(val));
    }

    private List<String> toStringList(Object val) {
        if (val instanceof List<?> list) {
            return list.stream().map(o -> String.valueOf(o).trim().toUpperCase()).toList();
        }
        if (val instanceof String s && !s.isBlank()) {
            return Arrays.stream(s.split(",")).map(String::trim).map(String::toUpperCase).toList();
        }
        return Collections.emptyList();
    }
}
