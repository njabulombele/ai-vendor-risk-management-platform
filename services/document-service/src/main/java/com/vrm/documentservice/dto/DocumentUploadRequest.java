package com.vrm.documentservice.dto;

import com.vrm.documentservice.domain.entity.ComplianceDocument;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DocumentUploadRequest {

    @NotBlank(message = "Vendor ID is required")
    private String vendorId;

    @NotBlank(message = "Vendor name is required")
    private String vendorName;

    @NotNull(message = "Document type is required")
    private ComplianceDocument.DocumentType documentType;

    private LocalDateTime expiryDate;
}
