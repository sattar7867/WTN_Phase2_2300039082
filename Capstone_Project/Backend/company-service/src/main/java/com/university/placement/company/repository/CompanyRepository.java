package com.university.placement.company.repository;

import com.university.placement.company.entity.Company;
import com.university.placement.company.entity.VerificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {

    boolean existsByCompanyNameIgnoreCase(String companyName);

    boolean existsByHrEmailIgnoreCase(String hrEmail);

    boolean existsByUserId(Long userId);

    Optional<Company> findByUserId(Long userId);

    Optional<Company> findByCompanyNameIgnoreCase(String companyName);

    long countByVerificationStatus(VerificationStatus status);

    @Query("""
            SELECT c FROM Company c
            WHERE (:industry IS NULL OR UPPER(c.industry) LIKE UPPER(CONCAT('%', :industry, '%')))
              AND (:status IS NULL OR c.verificationStatus = :status)
            ORDER BY c.companyName ASC
            """)
    List<Company> searchCompanies(@Param("industry") String industry,
                                  @Param("status") VerificationStatus status);
}
