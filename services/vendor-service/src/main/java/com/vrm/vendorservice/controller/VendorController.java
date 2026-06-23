package com.vrm.vendorservice.controller;

import com.vrm.vendorservice.domain.entity.Vendor;
import com.vrm.vendorservice.dto.ContractExpiryResponse;
import com.vrm.vendorservice.dto.RiskSummaryResponse;
import com.vrm.vendorservice.dto.RiskTrendResponse;
import com.vrm.vendorservice.dto.VendorRequest;
import com.vrm.vendorservice.dto.VendorResponse;
import com.vrm.vendorservice.service.VendorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/vendors")
@RequiredArgsConstructor
@Tag(name = "Vendors", description = "Vendor management and risk tracking")
@SecurityRequirement(name = "bearerAuth")
public class VendorController {

    private final VendorService vendorService;

    @PostMapping
    @Operation(summary = "Onboard a new vendor")
    public ResponseEntity<VendorResponse> createVendor(@Valid @RequestBody VendorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vendorService.createVendor(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get vendor by ID")
    public ResponseEntity<VendorResponse> getVendorById(@PathVariable String id) {
        return ResponseEntity.ok(vendorService.getVendorById(id));
    }

    @GetMapping
    @Operation(summary = "Get all vendors (paginated)")
    public ResponseEntity<Page<VendorResponse>> getAllVendors(Pageable pageable) {
        return ResponseEntity.ok(vendorService.getAllVendors(pageable));
    }

    @GetMapping("/search")
    @Operation(summary = "Search vendors")
    public ResponseEntity<Page<VendorResponse>> searchVendors(
            @RequestParam String query,
            Pageable pageable) {
        return ResponseEntity.ok(vendorService.searchVendors(query, pageable));
    }

    @GetMapping("/by-risk-category")
    @Operation(summary = "Filter vendors by risk category")
    public ResponseEntity<Page<VendorResponse>> getVendorsByRiskCategory(
            @RequestParam Vendor.RiskCategory category,
            Pageable pageable) {
        return ResponseEntity.ok(vendorService.getVendorsByRiskCategory(category, pageable));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update vendor details")
    public ResponseEntity<VendorResponse> updateVendor(
            @PathVariable String id,
            @Valid @RequestBody VendorRequest request) {
        return ResponseEntity.ok(vendorService.updateVendor(id, request));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update vendor status")
    public ResponseEntity<VendorResponse> updateVendorStatus(
            @PathVariable String id,
            @RequestBody Map<String, String> body) {
        Vendor.VendorStatus status = Vendor.VendorStatus.valueOf(body.get("status"));
        return ResponseEntity.ok(vendorService.updateStatus(id, status));
    }

    @PatchMapping("/{id}/risk-score")
    @Operation(summary = "Update vendor risk score (called by AI service)")
    public ResponseEntity<Void> updateRiskScore(
            @PathVariable String id,
            @RequestBody Map<String, Double> body) {
        vendorService.updateRiskScore(id, body.get("score"));
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete / offboard vendor")
    public ResponseEntity<Void> deleteVendor(@PathVariable String id) {
        vendorService.deleteVendor(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/risk-summary")
    @Operation(summary = "Get risk summary dashboard data")
    public ResponseEntity<RiskSummaryResponse> getRiskSummary() {
        return ResponseEntity.ok(vendorService.getRiskSummary());
    }

    @GetMapping("/risk-trend")
    @Operation(summary = "Get risk trend analytics including expiring contracts and top risk vendors")
    public ResponseEntity<RiskTrendResponse> getRiskTrend() {
        return ResponseEntity.ok(vendorService.getRiskTrend());
    }

    @GetMapping("/expiring-contracts")
    @Operation(summary = "Get vendors with contracts expiring within N days")
    public ResponseEntity<List<ContractExpiryResponse>> getExpiringContracts(
            @RequestParam(defaultValue = "90") int daysAhead) {
        return ResponseEntity.ok(vendorService.getExpiringContracts(daysAhead));
    }
}
