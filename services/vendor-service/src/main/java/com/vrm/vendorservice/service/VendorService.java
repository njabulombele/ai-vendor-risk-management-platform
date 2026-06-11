package com.vrm.vendorservice.service;

import com.vrm.vendorservice.domain.entity.Vendor;
import com.vrm.vendorservice.domain.entity.Incident;
import com.vrm.vendorservice.domain.repository.IncidentRepository;
import com.vrm.vendorservice.domain.repository.VendorRepository;
import com.vrm.vendorservice.dto.RiskSummaryResponse;
import com.vrm.vendorservice.dto.VendorRequest;
import com.vrm.vendorservice.dto.VendorResponse;
import com.vrm.vendorservice.exception.DuplicateRegistrationException;
import com.vrm.vendorservice.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class VendorService {

    private final VendorRepository vendorRepository;
    private final IncidentRepository incidentRepository;

    @Transactional
    @CacheEvict(value = "vendors", allEntries = true)
    public VendorResponse createVendor(VendorRequest request) {
        if (vendorRepository.existsByRegistrationNumber(request.getRegistrationNumber())) {
            throw new DuplicateRegistrationException(
                    "Vendor already exists with registration: " + request.getRegistrationNumber());
        }

        Vendor vendor = Vendor.builder()
                .name(request.getName())
                .registrationNumber(request.getRegistrationNumber())
                .website(request.getWebsite())
                .country(request.getCountry())
                .industry(request.getIndustry())
                .description(request.getDescription())
                .riskCategory(request.getRiskCategory())
                .ownerId(request.getOwnerId())
                .ownerEmail(request.getOwnerEmail())
                .contractStartDate(request.getContractStartDate())
                .contractEndDate(request.getContractEndDate())
                .primaryContactName(request.getPrimaryContactName())
                .primaryContactEmail(request.getPrimaryContactEmail())
                .primaryContactPhone(request.getPrimaryContactPhone())
                .build();

        Vendor saved = vendorRepository.save(vendor);
        log.info("Vendor created: {} ({})", saved.getName(), saved.getId());
        return mapToResponse(saved);
    }

    @Cacheable(value = "vendors", key = "#id")
    public VendorResponse getVendorById(String id) {
        Vendor vendor = vendorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found: " + id));
        return mapToResponse(vendor);
    }

    public Page<VendorResponse> getAllVendors(Pageable pageable) {
        return vendorRepository.findAll(pageable).map(this::mapToResponse);
    }

    public Page<VendorResponse> searchVendors(String query, Pageable pageable) {
        return vendorRepository.searchVendors(query, pageable).map(this::mapToResponse);
    }

    public Page<VendorResponse> getVendorsByRiskCategory(Vendor.RiskCategory category, Pageable pageable) {
        return vendorRepository.findByRiskCategory(category, pageable).map(this::mapToResponse);
    }

    @Transactional
    @CacheEvict(value = "vendors", key = "#id")
    public VendorResponse updateVendor(String id, VendorRequest request) {
        Vendor vendor = vendorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found: " + id));

        vendor.setName(request.getName());
        vendor.setWebsite(request.getWebsite());
        vendor.setCountry(request.getCountry());
        vendor.setIndustry(request.getIndustry());
        vendor.setDescription(request.getDescription());
        vendor.setRiskCategory(request.getRiskCategory());
        vendor.setOwnerId(request.getOwnerId());
        vendor.setOwnerEmail(request.getOwnerEmail());
        vendor.setContractStartDate(request.getContractStartDate());
        vendor.setContractEndDate(request.getContractEndDate());
        vendor.setPrimaryContactName(request.getPrimaryContactName());
        vendor.setPrimaryContactEmail(request.getPrimaryContactEmail());
        vendor.setPrimaryContactPhone(request.getPrimaryContactPhone());

        Vendor updated = vendorRepository.save(vendor);
        log.info("Vendor updated: {}", updated.getId());
        return mapToResponse(updated);
    }

    @Transactional
    @CacheEvict(value = "vendors", key = "#id")
    public void updateRiskScore(String id, Double score) {
        Vendor vendor = vendorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found: " + id));
        vendor.setRiskScore(score);
        vendor.setLastAssessmentDate(LocalDateTime.now());
        vendorRepository.save(vendor);
        log.info("Risk score updated for vendor {}: {}", id, score);
    }

    @Transactional
    @CacheEvict(value = "vendors", key = "#id")
    public VendorResponse updateStatus(String id, Vendor.VendorStatus status) {
        Vendor vendor = vendorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found: " + id));
        vendor.setStatus(status);
        Vendor saved = vendorRepository.save(vendor);
        return mapToResponse(saved);
    }

    @Transactional
    @CacheEvict(value = "vendors", allEntries = true)
    public void deleteVendor(String id) {
        if (!vendorRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vendor not found: " + id);
        }
        vendorRepository.deleteById(id);
        log.info("Vendor deleted: {}", id);
    }

    public RiskSummaryResponse getRiskSummary() {
        List<Object[]> riskCounts = vendorRepository.countByRiskCategory();
        Map<Vendor.RiskCategory, Long> riskMap = riskCounts.stream()
                .collect(Collectors.toMap(
                        row -> (Vendor.RiskCategory) row[0],
                        row -> (Long) row[1]));

        List<Vendor> allVendors = vendorRepository.findAll();
        double avgScore = allVendors.stream()
                .filter(v -> v.getRiskScore() != null)
                .mapToDouble(Vendor::getRiskScore)
                .average()
                .orElse(0.0);

        Map<String, Long> byCountry = allVendors.stream()
                .collect(Collectors.groupingBy(v ->
                        v.getCountry() != null ? v.getCountry() : "Unknown", Collectors.counting()));

        Map<String, Long> byIndustry = allVendors.stream()
                .collect(Collectors.groupingBy(v ->
                        v.getIndustry() != null ? v.getIndustry() : "Unknown", Collectors.counting()));

        List<Object[]> incidentSeverityCounts = incidentRepository.countBySeverity();

        return RiskSummaryResponse.builder()
                .totalVendors(vendorRepository.count())
                .criticalVendors(riskMap.getOrDefault(Vendor.RiskCategory.CRITICAL, 0L))
                .highVendors(riskMap.getOrDefault(Vendor.RiskCategory.HIGH, 0L))
                .mediumVendors(riskMap.getOrDefault(Vendor.RiskCategory.MEDIUM, 0L))
                .lowVendors(riskMap.getOrDefault(Vendor.RiskCategory.LOW, 0L))
                .openIncidents(incidentRepository.findByStatus(
                        Incident.IncidentStatus.OPEN,
                        Pageable.unpaged()).getTotalElements())
                .averageRiskScore(Math.round(avgScore * 100.0) / 100.0)
                .vendorsByCountry(byCountry)
                .vendorsByIndustry(byIndustry)
                .build();
    }

    private VendorResponse mapToResponse(Vendor vendor) {
        long incidentCount = incidentRepository.countByVendorId(vendor.getId());
        return VendorResponse.builder()
                .id(vendor.getId())
                .name(vendor.getName())
                .registrationNumber(vendor.getRegistrationNumber())
                .website(vendor.getWebsite())
                .country(vendor.getCountry())
                .industry(vendor.getIndustry())
                .description(vendor.getDescription())
                .riskCategory(vendor.getRiskCategory())
                .status(vendor.getStatus())
                .riskScore(vendor.getRiskScore())
                .ownerId(vendor.getOwnerId())
                .ownerEmail(vendor.getOwnerEmail())
                .contractStartDate(vendor.getContractStartDate())
                .contractEndDate(vendor.getContractEndDate())
                .primaryContactName(vendor.getPrimaryContactName())
                .primaryContactEmail(vendor.getPrimaryContactEmail())
                .primaryContactPhone(vendor.getPrimaryContactPhone())
                .lastAssessmentDate(vendor.getLastAssessmentDate())
                .incidentCount(incidentCount)
                .createdAt(vendor.getCreatedAt())
                .updatedAt(vendor.getUpdatedAt())
                .build();
    }
}
