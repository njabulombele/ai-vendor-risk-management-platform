package com.vrm.vendorservice.dto;

import com.vrm.vendorservice.domain.entity.Vendor;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VendorRequest {

    @NotBlank(message = "Vendor name is required")
    private String name;

    @NotBlank(message = "Registration number is required")
    private String registrationNumber;

    private String website;

    @NotBlank(message = "Country is required")
    private String country;

    @NotBlank(message = "Industry is required")
    private String industry;

    private String description;

    @NotNull(message = "Risk category is required")
    private Vendor.RiskCategory riskCategory;

    private String ownerId;

    private String ownerEmail;

    private LocalDateTime contractStartDate;

    private LocalDateTime contractEndDate;

    private String primaryContactName;

    @Email(message = "Primary contact email must be valid")
    private String primaryContactEmail;

    private String primaryContactPhone;
}
