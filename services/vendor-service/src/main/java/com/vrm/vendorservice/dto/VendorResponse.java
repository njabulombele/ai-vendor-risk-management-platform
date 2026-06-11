package com.vrm.vendorservice.dto;

import com.vrm.vendorservice.domain.entity.Vendor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VendorResponse {
    private String id;
    private String name;
    private String registrationNumber;
    private String website;
    private String country;
    private String industry;
    private String description;
    private Vendor.RiskCategory riskCategory;
    private Vendor.VendorStatus status;
    private Double riskScore;
    private String ownerId;
    private String ownerEmail;
    private LocalDateTime contractStartDate;
    private LocalDateTime contractEndDate;
    private String primaryContactName;
    private String primaryContactEmail;
    private String primaryContactPhone;
    private LocalDateTime lastAssessmentDate;
    private long incidentCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
