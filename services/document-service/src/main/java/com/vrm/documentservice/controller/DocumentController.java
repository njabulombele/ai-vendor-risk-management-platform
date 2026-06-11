package com.vrm.documentservice.controller;

import com.vrm.documentservice.domain.entity.ComplianceDocument;
import com.vrm.documentservice.dto.DocumentResponse;
import com.vrm.documentservice.dto.DocumentUploadRequest;
import com.vrm.documentservice.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/documents")
@RequiredArgsConstructor
@Tag(name = "Documents", description = "Compliance document management with S3 storage")
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a compliance document to S3")
    public ResponseEntity<DocumentResponse> uploadDocument(
            @RequestPart("file") MultipartFile file,
            @RequestPart("metadata") @Valid DocumentUploadRequest request,
            @RequestHeader(value = "X-User-Id", defaultValue = "system") String uploadedById)
            throws IOException {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(documentService.uploadDocument(file, request, uploadedById));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get document metadata by ID")
    public ResponseEntity<DocumentResponse> getDocument(@PathVariable String id) {
        return ResponseEntity.ok(documentService.getDocumentById(id));
    }

    @GetMapping("/{id}/download-url")
    @Operation(summary = "Get a 15-minute pre-signed S3 download URL")
    public ResponseEntity<Map<String, String>> getDownloadUrl(@PathVariable String id) {
        String url = documentService.getDownloadUrl(id);
        return ResponseEntity.ok(Map.of("url", url, "expiresInMinutes", "15"));
    }

    @GetMapping("/vendor/{vendorId}")
    @Operation(summary = "Get all documents for a vendor")
    public ResponseEntity<Page<DocumentResponse>> getDocumentsByVendor(
            @PathVariable String vendorId,
            Pageable pageable) {
        return ResponseEntity.ok(documentService.getDocumentsByVendor(vendorId, pageable));
    }

    @GetMapping("/expiring")
    @Operation(summary = "Get documents expiring within N days")
    public ResponseEntity<List<DocumentResponse>> getExpiringDocuments(
            @RequestParam(defaultValue = "30") int daysAhead) {
        return ResponseEntity.ok(documentService.getExpiringDocuments(daysAhead));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update document status")
    public ResponseEntity<DocumentResponse> updateStatus(
            @PathVariable String id,
            @RequestBody Map<String, String> body) {
        ComplianceDocument.DocumentStatus status =
                ComplianceDocument.DocumentStatus.valueOf(body.get("status"));
        return ResponseEntity.ok(documentService.updateStatus(id, status));
    }

    @PatchMapping("/{id}/ai-analysis")
    @Operation(summary = "Store AI analysis results (called by AI service)")
    public ResponseEntity<DocumentResponse> updateAiAnalysis(
            @PathVariable String id,
            @RequestBody Map<String, Object> body) {
        Double riskScore = body.get("riskScore") != null
                ? Double.parseDouble(body.get("riskScore").toString()) : null;
        String summary = (String) body.get("summary");
        String flaggedKeywords = (String) body.get("flaggedKeywords");
        return ResponseEntity.ok(documentService.updateAiAnalysis(id, riskScore, summary, flaggedKeywords));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a document (removes from S3 and database)")
    public ResponseEntity<Void> deleteDocument(@PathVariable String id) {
        documentService.deleteDocument(id);
        return ResponseEntity.noContent().build();
    }
}
