package com.university.placement.eligibility.repository;

import com.university.placement.eligibility.entity.EligibilityCheckLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EligibilityCheckLogRepository extends JpaRepository<EligibilityCheckLog, Long> {
    List<EligibilityCheckLog> findByStudentIdOrderByCheckedAtDesc(Long studentId);
    List<EligibilityCheckLog> findByDriveIdOrderByCheckedAtDesc(Long driveId);
    List<EligibilityCheckLog> findByStudentIdAndDriveIdOrderByCheckedAtDesc(Long studentId, Long driveId);
}
