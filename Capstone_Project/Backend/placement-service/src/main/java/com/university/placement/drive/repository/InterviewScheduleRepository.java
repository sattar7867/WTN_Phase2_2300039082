package com.university.placement.drive.repository;

import com.university.placement.drive.entity.InterviewSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterviewScheduleRepository extends JpaRepository<InterviewSchedule, Long> {
    List<InterviewSchedule> findByDriveId(Long driveId);
    List<InterviewSchedule> findByStudentId(Long studentId);
    List<InterviewSchedule> findByApplicationId(Long applicationId);
    long countByStatus(InterviewSchedule.InterviewStatus status);
    long countByResult(InterviewSchedule.InterviewResult result);
}
