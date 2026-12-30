package com.university.placement.drive.repository;

import com.university.placement.drive.entity.FinalSelection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface FinalSelectionRepository extends JpaRepository<FinalSelection, Long> {
    List<FinalSelection> findByDriveId(Long driveId);
    List<FinalSelection> findByStudentId(Long studentId);
    Optional<FinalSelection> findByDriveIdAndStudentId(Long driveId, Long studentId);
    long countByStatus(FinalSelection.SelectionStatus status);

    @Query("""
            SELECT s.companyName, COUNT(s), AVG(s.offeredPackageLpa), MAX(s.offeredPackageLpa)
            FROM FinalSelection s
            WHERE s.status = :status
            GROUP BY s.companyName
            ORDER BY COUNT(s) DESC
            """)
    List<Object[]> getCompanySelectionStats(@Param("status") FinalSelection.SelectionStatus status);

    @Query("SELECT MAX(s.offeredPackageLpa) FROM FinalSelection s WHERE s.status = :status")
    BigDecimal getHighestOfferedPackage(@Param("status") FinalSelection.SelectionStatus status);

    @Query("SELECT AVG(s.offeredPackageLpa) FROM FinalSelection s WHERE s.status = :status")
    Double getAverageOfferedPackage(@Param("status") FinalSelection.SelectionStatus status);
}
