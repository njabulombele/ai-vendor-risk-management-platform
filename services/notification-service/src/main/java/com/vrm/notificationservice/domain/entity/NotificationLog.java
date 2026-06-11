package com.vrm.notificationservice.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "notification_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String recipient;

    @Column(nullable = false)
    private String subject;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationType type;

    @Column
    private String vendorId;

    @Column
    private String documentId;

    @Column(nullable = false)
    private boolean sent;

    @Column
    private String errorMessage;

    @Column(nullable = false)
    @Builder.Default
    private int retryCount = 0;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    public enum NotificationType {
        DOCUMENT_EXPIRY_ALERT,
        HIGH_RISK_VENDOR_ALERT,
        INCIDENT_REPORTED,
        INCIDENT_RESOLVED,
        VENDOR_ONBOARDED,
        COMPLIANCE_GAP_ALERT,
        GENERAL
    }
}
