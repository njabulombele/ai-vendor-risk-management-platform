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
public class ContractExpiryResponse {
    private String vendorId;
    private String vendorName;
    private String industry;
    private String country;
    private Vendor.RiskCategory riskCategory;
    private Double riskScore;
    private LocalDateTime contractEndDate;
    private long daysUntilExpiry;
    private String ownerEmail;
}
