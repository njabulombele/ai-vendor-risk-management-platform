package com.vrm.vendorservice.controller;

import com.vrm.vendorservice.domain.entity.Incident;
import com.vrm.vendorservice.dto.IncidentRequest;
import com.vrm.vendorservice.dto.IncidentResponse;
import com.vrm.vendorservice.service.IncidentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Incidents", description = "Vendor incident reporting and tracking")
public class IncidentController {

    private final IncidentService incidentService;

    @PostMapping("/vendors/{vendorId}/incidents")
    @Operation(summary = "Report a new incident for a vendor")
    public ResponseEntity<IncidentResponse> reportIncident(
            @PathVariable String vendorId,
            @Valid @RequestBody IncidentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(incidentService.reportIncident(vendorId, request));
    }

    @GetMapping("/vendors/{vendorId}/incidents")
    @Operation(summary = "Get all incidents for a vendor")
    public ResponseEntity<Page<IncidentResponse>> getVendorIncidents(
            @PathVariable String vendorId,
            Pageable pageable) {
        return ResponseEntity.ok(incidentService.getIncidentsByVendor(vendorId, pageable));
    }

    @GetMapping("/incidents")
    @Operation(summary = "Get all incidents across all vendors")
    public ResponseEntity<Page<IncidentResponse>> getAllIncidents(Pageable pageable) {
        return ResponseEntity.ok(incidentService.getAllIncidents(pageable));
    }

    @PatchMapping("/incidents/{id}/resolve")
    @Operation(summary = "Resolve an incident")
    public ResponseEntity<IncidentResponse> resolveIncident(
            @PathVariable String id,
            @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(incidentService.resolveIncident(id, body.get("resolutionNotes")));
    }

    @PatchMapping("/incidents/{id}/status")
    @Operation(summary = "Update incident status")
    public ResponseEntity<IncidentResponse> updateStatus(
            @PathVariable String id,
            @RequestBody Map<String, String> body) {
        Incident.IncidentStatus status = Incident.IncidentStatus.valueOf(body.get("status"));
        return ResponseEntity.ok(incidentService.updateIncidentStatus(id, status));
    }
}
