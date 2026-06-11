package com.vrm.vendorservice.service;

import com.vrm.vendorservice.domain.entity.Incident;
import com.vrm.vendorservice.domain.entity.Vendor;
import com.vrm.vendorservice.domain.repository.IncidentRepository;
import com.vrm.vendorservice.domain.repository.VendorRepository;
import com.vrm.vendorservice.dto.IncidentRequest;
import com.vrm.vendorservice.dto.IncidentResponse;
import com.vrm.vendorservice.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final VendorRepository vendorRepository;

    @Transactional
    public IncidentResponse reportIncident(String vendorId, IncidentRequest request) {
        Vendor vendor = vendorRepository.findById(vendorId)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found: " + vendorId));

        Incident incident = Incident.builder()
                .vendor(vendor)
                .title(request.getTitle())
                .description(request.getDescription())
                .severity(request.getSeverity())
                .reportedById(request.getReportedById())
                .reportedAt(LocalDateTime.now())
                .status(Incident.IncidentStatus.OPEN)
                .build();

        Incident saved = incidentRepository.save(incident);
        log.info("Incident reported for vendor {}: {} ({})", vendorId, saved.getTitle(), saved.getSeverity());
        return mapToResponse(saved);
    }

    public Page<IncidentResponse> getIncidentsByVendor(String vendorId, Pageable pageable) {
        vendorRepository.findById(vendorId)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found: " + vendorId));
        return incidentRepository.findByVendorId(vendorId, pageable).map(this::mapToResponse);
    }

    public Page<IncidentResponse> getAllIncidents(Pageable pageable) {
        return incidentRepository.findAll(pageable).map(this::mapToResponse);
    }

    @Transactional
    public IncidentResponse resolveIncident(String incidentId, String resolutionNotes) {
        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new ResourceNotFoundException("Incident not found: " + incidentId));

        incident.setStatus(Incident.IncidentStatus.RESOLVED);
        incident.setResolvedAt(LocalDateTime.now());
        incident.setResolutionNotes(resolutionNotes);

        Incident saved = incidentRepository.save(incident);
        log.info("Incident resolved: {}", incidentId);
        return mapToResponse(saved);
    }

    @Transactional
    public IncidentResponse updateIncidentStatus(String incidentId, Incident.IncidentStatus status) {
        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new ResourceNotFoundException("Incident not found: " + incidentId));
        incident.setStatus(status);
        if (status == Incident.IncidentStatus.RESOLVED || status == Incident.IncidentStatus.CLOSED) {
            incident.setResolvedAt(LocalDateTime.now());
        }
        return mapToResponse(incidentRepository.save(incident));
    }

    private IncidentResponse mapToResponse(Incident incident) {
        return IncidentResponse.builder()
                .id(incident.getId())
                .vendorId(incident.getVendor().getId())
                .vendorName(incident.getVendor().getName())
                .title(incident.getTitle())
                .description(incident.getDescription())
                .severity(incident.getSeverity())
                .status(incident.getStatus())
                .reportedById(incident.getReportedById())
                .reportedAt(incident.getReportedAt())
                .resolvedAt(incident.getResolvedAt())
                .resolutionNotes(incident.getResolutionNotes())
                .createdAt(incident.getCreatedAt())
                .build();
    }
}
