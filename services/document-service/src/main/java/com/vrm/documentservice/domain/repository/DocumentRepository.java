package com.vrm.documentservice.domain.repository;

import com.vrm.documentservice.domain.entity.ComplianceDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DocumentRepository extends JpaRepository<ComplianceDocument, String> {

    Page<ComplianceDocument> findByVendorId(String vendorId, Pageable pageable);

    List<ComplianceDocument> findByVendorIdAndDocumentType(
            String vendorId, ComplianceDocument.DocumentType documentType);

    @Query("SELECT d FROM ComplianceDocument d WHERE d.expiryDate BETWEEN :now AND :deadline")
    List<ComplianceDocument> findExpiringDocuments(
            @Param("now") LocalDateTime now,
            @Param("deadline") LocalDateTime deadline);

    List<ComplianceDocument> findByStatus(ComplianceDocument.DocumentStatus status);

    @Query("SELECT d FROM ComplianceDocument d WHERE d.expiryDate < :now AND d.status != 'EXPIRED'")
    List<ComplianceDocument> findExpiredDocuments(@Param("now") LocalDateTime now);

    long countByVendorId(String vendorId);

    @Query("SELECT d.documentType, COUNT(d) FROM ComplianceDocument d GROUP BY d.documentType")
    List<Object[]> countByDocumentType();
}
