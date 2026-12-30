package com.university.placement.student.repository;

import com.university.placement.student.entity.PlacementStatus;
import com.university.placement.student.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByRollNumberIgnoreCase(String rollNumber);

    Optional<Student> findByEmailIgnoreCase(String email);

    Optional<Student> findByUserId(Long userId);

    boolean existsByRollNumberIgnoreCase(String rollNumber);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByUserId(Long userId);

    long countByPlacementStatus(PlacementStatus status);

    @Query("""
            SELECT s FROM Student s
            WHERE (:branch IS NULL OR UPPER(s.branch) = UPPER(:branch))
              AND (:minCgpa IS NULL OR s.cgpa >= :minCgpa)
              AND (:maxBacklogs IS NULL OR s.activeBacklogs <= :maxBacklogs)
              AND (:placementStatus IS NULL OR s.placementStatus = :placementStatus)
            ORDER BY s.cgpa DESC, s.fullName ASC
            """)
    List<Student> searchStudents(
            @Param("branch") String branch,
            @Param("minCgpa") BigDecimal minCgpa,
            @Param("maxBacklogs") Integer maxBacklogs,
            @Param("placementStatus") PlacementStatus placementStatus
    );

    @Query("""
            SELECT s.branch, COUNT(s),
                   SUM(CASE WHEN s.placementStatus = :placedStatus THEN 1 ELSE 0 END)
            FROM Student s
            GROUP BY s.branch
            ORDER BY s.branch
            """)
    List<Object[]> getBranchPlacementBreakdown(@Param("placedStatus") PlacementStatus placedStatus);

    @Query("SELECT AVG(s.cgpa) FROM Student s")
    Double getAverageCgpa();

    @Query("SELECT MAX(s.offeredPackageLpa) FROM Student s WHERE s.placementStatus = :placedStatus")
    BigDecimal getHighestPackage(@Param("placedStatus") PlacementStatus placedStatus);

    @Query("SELECT AVG(s.offeredPackageLpa) FROM Student s WHERE s.placementStatus = :placedStatus")
    Double getAveragePackage(@Param("placedStatus") PlacementStatus placedStatus);
}
