package com.vrm.vendorservice.dto;

import com.vrm.vendorservice.domain.entity.Incident;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class IncidentRequest {

    @NotBlank(message = "Incident title is required")
    private String title;

    @NotBlank(message = "Incident description is required")
    private String description;

    @NotNull(message = "Severity is required")
    private Incident.Severity severity;

    private String reportedById;
}
