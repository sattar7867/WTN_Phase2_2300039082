package com.university.placement.student.service;

import com.university.placement.student.dto.*;
import com.university.placement.student.entity.PlacementStatus;
import com.university.placement.student.entity.Student;
import com.university.placement.student.exception.DuplicateResourceException;
import com.university.placement.student.exception.ResourceNotFoundException;
import com.university.placement.student.repository.StudentRepository;
import com.university.placement.student.security.UserPrincipal;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public StudentResponse createStudent(StudentRequest request, UserPrincipal principal) {
        String normalizedRoll = request.getRollNumber().trim().toUpperCase();
        String normalizedEmail = request.getEmail().trim().toLowerCase();

        if (studentRepository.existsByRollNumberIgnoreCase(normalizedRoll)) {
            throw new DuplicateResourceException("Student already exists with roll number: " + normalizedRoll);
        }
        if (studentRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("Student already exists with email: " + normalizedEmail);
        }

        Long targetUserId = request.getUserId();
        if (targetUserId == null && principal != null && "STUDENT".equalsIgnoreCase(principal.getRole())) {
            targetUserId = principal.getUserId();
        }
        if (targetUserId != null && studentRepository.existsByUserId(targetUserId)) {
            throw new DuplicateResourceException("Student profile already exists for userId: " + targetUserId);
        }

        Student student = new Student();
        student.setUserId(targetUserId);
        student.setRollNumber(normalizedRoll);
        student.setFullName(request.getFullName().trim());
        student.setEmail(normalizedEmail);
        student.setPhone(request.getPhone());
        student.setBranch(request.getBranch().trim().toUpperCase());
        student.setSemester(request.getSemester());
        student.setGraduationYear(request.getGraduationYear());
        student.setCgpa(request.getCgpa());
        student.setTenthPercentage(request.getTenthPercentage());
        student.setTwelfthPercentage(request.getTwelfthPercentage());
        student.setActiveBacklogs(request.getActiveBacklogs() == null ? 0 : request.getActiveBacklogs());
        student.setSkills(request.getSkills());
        student.setResumeUrl(request.getResumeUrl());
        student.setPlacementStatus(PlacementStatus.UNPLACED);

        return StudentResponse.fromEntity(studentRepository.save(student));
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> getAllStudents(String branch, BigDecimal minCgpa, Integer maxBacklogs, PlacementStatus status) {
        String cleanBranch = (branch == null || branch.isBlank()) ? null : branch.trim().toUpperCase();
        return studentRepository.searchStudents(cleanBranch, minCgpa, maxBacklogs, status)
                .stream()
                .map(StudentResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        return StudentResponse.fromEntity(findStudentById(id));
    }

    @Transactional(readOnly = true)
    public StudentResponse getStudentByRollNumber(String rollNumber) {
        Student student = studentRepository.findByRollNumberIgnoreCase(rollNumber.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with roll number: " + rollNumber));
        return StudentResponse.fromEntity(student);
    }

    @Transactional(readOnly = true)
    public StudentResponse getStudentByUserId(Long userId) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for userId: " + userId));
        return StudentResponse.fromEntity(student);
    }

    public StudentResponse updateStudent(Long id, StudentRequest request, UserPrincipal principal) {
        Student student = findStudentById(id);
        verifyOwnerOrAdmin(student, principal);

        String normalizedRoll = request.getRollNumber().trim().toUpperCase();
        String normalizedEmail = request.getEmail().trim().toLowerCase();

        if (!student.getRollNumber().equalsIgnoreCase(normalizedRoll)
                && studentRepository.existsByRollNumberIgnoreCase(normalizedRoll)) {
            throw new DuplicateResourceException("Roll number already taken: " + normalizedRoll);
        }
        if (!student.getEmail().equalsIgnoreCase(normalizedEmail)
                && studentRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("Email already taken: " + normalizedEmail);
        }

        student.setRollNumber(normalizedRoll);
        student.setFullName(request.getFullName().trim());
        student.setEmail(normalizedEmail);
        student.setPhone(request.getPhone());
        student.setBranch(request.getBranch().trim().toUpperCase());
        student.setSemester(request.getSemester());
        student.setGraduationYear(request.getGraduationYear());
        student.setCgpa(request.getCgpa());
        student.setTenthPercentage(request.getTenthPercentage());
        student.setTwelfthPercentage(request.getTwelfthPercentage());
        student.setActiveBacklogs(request.getActiveBacklogs() == null ? 0 : request.getActiveBacklogs());
        student.setSkills(request.getSkills());
        student.setResumeUrl(request.getResumeUrl());

        return StudentResponse.fromEntity(studentRepository.save(student));
    }

    public StudentResponse updateAcademics(Long id, AcademicUpdateRequest request, UserPrincipal principal) {
        Student student = findStudentById(id);
        verifyOwnerOrAdmin(student, principal);

        if (request.getSemester() != null) {
            student.setSemester(request.getSemester());
        }
        student.setCgpa(request.getCgpa());
        if (request.getTenthPercentage() != null) {
            student.setTenthPercentage(request.getTenthPercentage());
        }
        if (request.getTwelfthPercentage() != null) {
            student.setTwelfthPercentage(request.getTwelfthPercentage());
        }
        student.setActiveBacklogs(request.getActiveBacklogs());

        return StudentResponse.fromEntity(studentRepository.save(student));
    }

    public StudentResponse updatePlacementStatus(Long id, PlacementStatusUpdateRequest request) {
        Student student = findStudentById(id);
        student.setPlacementStatus(request.getPlacementStatus());
        if (request.getPlacementStatus() == PlacementStatus.PLACED) {
            student.setPlacedCompany(request.getPlacedCompany());
            student.setOfferedPackageLpa(request.getOfferedPackageLpa());
        } else {
            student.setPlacedCompany(null);
            student.setOfferedPackageLpa(null);
        }
        return StudentResponse.fromEntity(studentRepository.save(student));
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> filterEligibleStudents(BigDecimal minCgpa, List<String> branches, Integer maxBacklogs) {
        Set<String> allowedBranches = new HashSet<>();
        if (branches != null) {
            for (String b : branches) {
                if (b != null && !b.isBlank()) {
                    allowedBranches.add(b.trim().toUpperCase());
                }
            }
        }
        boolean allowAllBranches = allowedBranches.isEmpty() || allowedBranches.contains("ALL");

        return studentRepository.searchStudents(null, minCgpa, maxBacklogs, null).stream()
                .filter(s -> allowAllBranches || allowedBranches.contains(s.getBranch().toUpperCase()))
                .map(StudentResponse::fromEntity)
                .toList();
    }

    public void deleteStudent(Long id) {
        Student student = findStudentById(id);
        studentRepository.delete(student);
    }

    @Transactional(readOnly = true)
    public StudentStatsResponse getStudentStats() {
        long total = studentRepository.count();
        long placed = studentRepository.countByPlacementStatus(PlacementStatus.PLACED);
        long unplaced = total - placed;
        double placementPct = total == 0 ? 0.0 : Math.round((placed * 10000.0) / total) / 100.0;

        Double avgCgpa = studentRepository.getAverageCgpa();
        BigDecimal highestPkg = studentRepository.getHighestPackage(PlacementStatus.PLACED);
        Double avgPkg = studentRepository.getAveragePackage(PlacementStatus.PLACED);

        List<StudentStatsResponse.BranchStat> branchStats = new ArrayList<>();
        for (Object[] row : studentRepository.getBranchPlacementBreakdown(PlacementStatus.PLACED)) {
            String branchName = String.valueOf(row[0]);
            long bTotal = ((Number) row[1]).longValue();
            long bPlaced = row[2] == null ? 0L : ((Number) row[2]).longValue();
            branchStats.add(new StudentStatsResponse.BranchStat(branchName, bTotal, bPlaced));
        }

        StudentStatsResponse stats = new StudentStatsResponse();
        stats.setTotalStudents(total);
        stats.setPlacedStudents(placed);
        stats.setUnplacedStudents(unplaced);
        stats.setPlacementPercentage(placementPct);
        stats.setAverageCgpa(avgCgpa == null ? 0.0 : Math.round(avgCgpa * 100.0) / 100.0);
        stats.setHighestPackageLpa(highestPkg == null ? BigDecimal.ZERO : highestPkg);
        stats.setAveragePackageLpa(avgPkg == null ? 0.0 : Math.round(avgPkg * 100.0) / 100.0);
        stats.setBranchWiseStats(branchStats);
        return stats;
    }

    private Student findStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
    }

    private void verifyOwnerOrAdmin(Student student, UserPrincipal principal) {
        if (principal == null || principal.isAdmin()) {
            return;
        }
        boolean ownsByUserId = student.getUserId() != null && student.getUserId().equals(principal.getUserId());
        boolean ownsByEmail = student.getEmail().equalsIgnoreCase(principal.getEmail());
        if (!ownsByUserId && !ownsByEmail) {
            throw new AccessDeniedException("You are not authorized to modify this student profile");
        }
    }
}
