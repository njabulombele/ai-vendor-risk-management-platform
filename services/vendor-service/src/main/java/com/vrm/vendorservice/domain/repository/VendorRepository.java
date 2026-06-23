package com.vrm.vendorservice.domain.repository;

import com.vrm.vendorservice.domain.entity.Vendor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VendorRepository extends JpaRepository<Vendor, String> {

    Optional<Vendor> findByRegistrationNumber(String registrationNumber);

    boolean existsByRegistrationNumber(String registrationNumber);

    Page<Vendor> findByRiskCategory(Vendor.RiskCategory riskCategory, Pageable pageable);

    Page<Vendor> findByStatus(Vendor.VendorStatus status, Pageable pageable);

    Page<Vendor> findByOwnerId(String ownerId, Pageable pageable);

    @Query("SELECT v FROM Vendor v WHERE " +
           "LOWER(v.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(v.industry) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(v.country) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Vendor> searchVendors(@Param("query") String query, Pageable pageable);

    @Query("SELECT v.riskCategory, COUNT(v) FROM Vendor v GROUP BY v.riskCategory")
    List<Object[]> countByRiskCategory();

    List<Vendor> findByRiskCategoryAndStatus(Vendor.RiskCategory riskCategory, Vendor.VendorStatus status);

    @Query("SELECT v FROM Vendor v WHERE v.contractEndDate BETWEEN :now AND :deadline ORDER BY v.contractEndDate ASC")
    List<Vendor> findVendorsWithExpiringContracts(
            @Param("now") java.time.LocalDateTime now,
            @Param("deadline") java.time.LocalDateTime deadline);

    @Query("SELECT v FROM Vendor v WHERE v.riskScore >= :minScore ORDER BY v.riskScore DESC")
    List<Vendor> findHighRiskVendors(@Param("minScore") double minScore);
}
