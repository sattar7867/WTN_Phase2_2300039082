package com.university.placement.drive.repository;

import com.university.placement.drive.entity.TestResult;
import com.university.placement.drive.entity.TestType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestResultRepository extends JpaRepository<TestResult, Long> {
    List<TestResult> findByDriveId(Long driveId);
    List<TestResult> findByStudentId(Long studentId);
    List<TestResult> findByApplicationId(Long applicationId);
    List<TestResult> findByDriveIdAndTestType(Long driveId, TestType testType);
    boolean existsByDriveIdAndStudentIdAndTestType(Long driveId, Long studentId, TestType testType);
    long countByPassed(boolean passed);
}
