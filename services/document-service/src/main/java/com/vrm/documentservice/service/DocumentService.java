package com.vrm.documentservice.service;

import com.vrm.documentservice.domain.entity.ComplianceDocument;
import com.vrm.documentservice.domain.repository.DocumentRepository;
import com.vrm.documentservice.dto.DocumentResponse;
import com.vrm.documentservice.dto.DocumentUploadRequest;
import com.vrm.documentservice.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final S3StorageService s3StorageService;

    @Transactional
    public DocumentResponse uploadDocument(MultipartFile file,
                                           DocumentUploadRequest request,
                                           String uploadedById) throws IOException {
        // Upload to S3
        String s3Key = s3StorageService.uploadFile(
                file, request.getVendorId(), request.getDocumentType().name());

        ComplianceDocument document = ComplianceDocument.builder()
                .vendorId(request.getVendorId())
                .vendorName(request.getVendorName())
                .fileName(s3Key.substring(s3Key.lastIndexOf("/") + 1))
                .originalFileName(file.getOriginalFilename())
                .documentType(request.getDocumentType())
                .s3Key(s3Key)
                .s3Bucket(s3StorageService.getBucketName())
                .fileSizeBytes(file.getSize())
                .contentType(file.getContentType())
                .expiryDate(request.getExpiryDate())
                .uploadedById(uploadedById)
                .status(ComplianceDocument.DocumentStatus.PENDING_REVIEW)
                .build();

        ComplianceDocument saved = documentRepository.save(document);
        log.info("Document uploaded: {} for vendor {}", saved.getOriginalFileName(), request.getVendorId());

        return mapToResponse(saved);
    }

    public DocumentResponse getDocumentById(String id) {
        ComplianceDocument doc = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + id));
        return mapToResponse(doc);
    }

    public Page<DocumentResponse> getDocumentsByVendor(String vendorId, Pageable pageable) {
        return documentRepository.findByVendorId(vendorId, pageable).map(this::mapToResponse);
    }

    public String getDownloadUrl(String id) {
        ComplianceDocument doc = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + id));
        return s3StorageService.generatePresignedUrl(doc.getS3Key(), Duration.ofMinutes(15));
    }

    @Transactional
    public DocumentResponse updateStatus(String id, ComplianceDocument.DocumentStatus status) {
        ComplianceDocument doc = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + id));
        doc.setStatus(status);
        return mapToResponse(documentRepository.save(doc));
    }

    @Transactional
    public DocumentResponse updateAiAnalysis(String id, Double riskScore,
                                              String summary, String flaggedKeywords) {
        ComplianceDocument doc = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + id));
        doc.setAiRiskScore(riskScore);
        doc.setAiAnalysisSummary(summary);
        doc.setFlaggedKeywords(flaggedKeywords);
        doc.setAiAnalyzed(true);
        doc.setAiAnalysisDate(LocalDateTime.now());
        return mapToResponse(documentRepository.save(doc));
    }

    public List<DocumentResponse> getExpiringDocuments(int daysAhead) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime deadline = now.plusDays(daysAhead);
        return documentRepository.findExpiringDocuments(now, deadline)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    /**
     * Scheduled job: marks expired documents daily at midnight.
     */
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void markExpiredDocuments() {
        List<ComplianceDocument> expired = documentRepository.findExpiredDocuments(LocalDateTime.now());
        expired.forEach(doc -> doc.setStatus(ComplianceDocument.DocumentStatus.EXPIRED));
        documentRepository.saveAll(expired);
        if (!expired.isEmpty()) {
            log.info("Marked {} documents as expired", expired.size());
        }
    }

    @Transactional
    public void deleteDocument(String id) {
        ComplianceDocument doc = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + id));
        s3StorageService.deleteFile(doc.getS3Key());
        documentRepository.delete(doc);
        log.info("Document deleted: {}", id);
    }

    private DocumentResponse mapToResponse(ComplianceDocument doc) {
        return DocumentResponse.builder()
                .id(doc.getId())
                .vendorId(doc.getVendorId())
                .vendorName(doc.getVendorName())
                .originalFileName(doc.getOriginalFileName())
                .documentType(doc.getDocumentType())
                .contentType(doc.getContentType())
                .fileSizeBytes(doc.getFileSizeBytes())
                .status(doc.getStatus())
                .expiryDate(doc.getExpiryDate())
                .uploadedById(doc.getUploadedById())
                .aiRiskScore(doc.getAiRiskScore())
                .aiAnalysisSummary(doc.getAiAnalysisSummary())
                .flaggedKeywords(doc.getFlaggedKeywords())
                .aiAnalyzed(doc.isAiAnalyzed())
                .aiAnalysisDate(doc.getAiAnalysisDate())
                .uploadedAt(doc.getUploadedAt())
                .build();
    }
}
