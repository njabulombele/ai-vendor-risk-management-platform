package com.vrm.documentservice.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "compliance_documents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComplianceDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String vendorId;

    @Column(nullable = false)
    private String vendorName;

    @Column(nullable = false)
    private String fileName;

    @Column(nullable = false)
    private String originalFileName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentType documentType;

    @Column(nullable = false)
    private String s3Key;

    @Column(nullable = false)
    private String s3Bucket;

    @Column
    private Long fileSizeBytes;

    @Column
    private String contentType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private DocumentStatus status = DocumentStatus.PENDING_REVIEW;

    @Column
    private LocalDateTime expiryDate;

    @Column
    private String uploadedById;

    // AI analysis results
    @Column
    private Double aiRiskScore;

    @Column(columnDefinition = "TEXT")
    private String aiAnalysisSummary;

    @Column(columnDefinition = "TEXT")
    private String flaggedKeywords;

    @Column
    private LocalDateTime aiAnalysisDate;

    @Column
    private boolean aiAnalyzed;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime uploadedAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum DocumentType {
        ISO_CERTIFICATE,
        SOC2_REPORT,
        GDPR_DPA,
        SECURITY_ASSESSMENT,
        CONTRACT,
        INSURANCE_CERTIFICATE,
        PENETRATION_TEST_REPORT,
        DATA_PROCESSING_AGREEMENT,
        NDA,
        OTHER
    }

    public enum DocumentStatus {
        PENDING_REVIEW,
        APPROVED,
        REJECTED,
        EXPIRED,
        UNDER_ANALYSIS
    }
}
