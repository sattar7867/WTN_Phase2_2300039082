package com.university.placement.drive.repository;

import com.university.placement.drive.entity.DriveStatus;
import com.university.placement.drive.entity.PlacementDrive;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlacementDriveRepository extends JpaRepository<PlacementDrive, Long> {
    List<PlacementDrive> findByCompanyId(Long companyId);
    List<PlacementDrive> findByStatus(DriveStatus status);
    long countByStatus(DriveStatus status);
}
