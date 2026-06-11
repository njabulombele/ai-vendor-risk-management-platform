package com.vrm.documentservice.dto;

import com.vrm.documentservice.domain.entity.ComplianceDocument;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentResponse {
    private String id;
    private String vendorId;
    private String vendorName;
    private String originalFileName;
    private ComplianceDocument.DocumentType documentType;
    private String contentType;
    private Long fileSizeBytes;
    private ComplianceDocument.DocumentStatus status;
    private LocalDateTime expiryDate;
    private String uploadedById;
    private Double aiRiskScore;
    private String aiAnalysisSummary;
    private String flaggedKeywords;
    private boolean aiAnalyzed;
    private LocalDateTime aiAnalysisDate;
    private LocalDateTime uploadedAt;
    private String downloadUrl;  // populated on demand
}
