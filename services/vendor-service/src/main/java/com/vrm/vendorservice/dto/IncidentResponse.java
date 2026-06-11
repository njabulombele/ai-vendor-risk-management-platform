package com.vrm.vendorservice.dto;

import com.vrm.vendorservice.domain.entity.Incident;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncidentResponse {
    private String id;
    private String vendorId;
    private String vendorName;
    private String title;
    private String description;
    private Incident.Severity severity;
    private Incident.IncidentStatus status;
    private String reportedById;
    private LocalDateTime reportedAt;
    private LocalDateTime resolvedAt;
    private String resolutionNotes;
    private LocalDateTime createdAt;
}
