package com.vrm.vendorservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskSummaryResponse {
    private long totalVendors;
    private long criticalVendors;
    private long highVendors;
    private long mediumVendors;
    private long lowVendors;
    private long openIncidents;
    private long criticalIncidents;
    private double averageRiskScore;
    private Map<String, Long> vendorsByCountry;
    private Map<String, Long> vendorsByIndustry;
}
