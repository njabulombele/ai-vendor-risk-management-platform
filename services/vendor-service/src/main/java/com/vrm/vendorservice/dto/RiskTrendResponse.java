package com.vrm.vendorservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskTrendResponse {
    private List<Map<String, Object>> riskDistributionOverTime;
    private List<VendorResponse> topRiskVendors;
    private List<ContractExpiryResponse> expiringContracts;
    private Map<String, Long> incidentsByMonth;
    private double complianceScore;
}
