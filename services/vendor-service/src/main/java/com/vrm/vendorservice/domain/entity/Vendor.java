package com.vrm.vendorservice.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "vendors")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vendor {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String registrationNumber;

    @Column
    private String website;

    @Column
    private String country;

    @Column
    private String industry;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RiskCategory riskCategory;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private VendorStatus status = VendorStatus.ACTIVE;

    @Column
    private Double riskScore;  // 0.0 - 100.0, populated by AI service

    @Column
    private String ownerId;   // User ID from user-service

    @Column
    private String ownerEmail;

    @Column
    private LocalDateTime lastAssessmentDate;

    @Column
    private LocalDateTime contractStartDate;

    @Column
    private LocalDateTime contractEndDate;

    @Column
    private String primaryContactName;

    @Column
    private String primaryContactEmail;

    @Column
    private String primaryContactPhone;

    @OneToMany(mappedBy = "vendor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Incident> incidents;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum RiskCategory {
        CRITICAL,
        HIGH,
        MEDIUM,
        LOW
    }

    public enum VendorStatus {
        ACTIVE,
        UNDER_REVIEW,
        SUSPENDED,
        OFFBOARDED
    }
}
