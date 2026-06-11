package com.vrm.notificationservice.service;

import com.vrm.notificationservice.domain.entity.NotificationLog;
import com.vrm.notificationservice.domain.repository.NotificationLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final NotificationLogRepository notificationLogRepository;

    @Async
    public void sendEmail(String to, String subject, String body,
                          NotificationLog.NotificationType type,
                          String vendorId, String documentId) {
        NotificationLog.NotificationLogBuilder logBuilder = NotificationLog.builder()
                .recipient(to)
                .subject(subject)
                .type(type)
                .vendorId(vendorId)
                .documentId(documentId);

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("[VRM Platform] " + subject);
            message.setText(body);
            message.setFrom("noreply@vrm-platform.com");

            mailSender.send(message);
            notificationLogRepository.save(logBuilder.sent(true).build());
            log.info("Email sent successfully to: {} | Subject: {}", to, subject);

        } catch (MailException ex) {
            log.error("Failed to send email to {}: {}", to, ex.getMessage());
            notificationLogRepository.save(logBuilder.sent(false)
                    .errorMessage(ex.getMessage()).build());
        }
    }

    public void sendDocumentExpiryAlert(String to, String vendorName,
                                         String documentType, long daysUntilExpiry) {
        String subject = String.format("Compliance Document Expiry Alert - %s", vendorName);
        String body = String.format("""
                COMPLIANCE DOCUMENT EXPIRY ALERT
                ─────────────────────────────────
                Vendor:        %s
                Document Type: %s
                Expires In:    %d days
                
                Please take immediate action to renew this document.
                Log in to the VRM Platform to review and upload updated documentation.
                
                This is an automated reminder from VRM Platform.
                """, vendorName, documentType.replace("_", " "), daysUntilExpiry);

        sendEmail(to, subject, body,
                NotificationLog.NotificationType.DOCUMENT_EXPIRY_ALERT, null, null);
    }

    public void sendHighRiskVendorAlert(String to, String vendorName,
                                         Double riskScore, String riskLevel) {
        String subject = String.format("HIGH RISK VENDOR ALERT - %s", vendorName);
        String body = String.format("""
                HIGH RISK VENDOR ALERT
                ──────────────────────
                Vendor:     %s
                Risk Score: %.1f / 100
                Risk Level: %s
                
                This vendor has been flagged as HIGH/CRITICAL risk by the AI scoring engine.
                
                Recommended Actions:
                - Immediate compliance review
                - Escalate to risk committee
                - Review all active contracts and data access
                
                Log in to the VRM Platform for full risk assessment details.
                """, vendorName, riskScore, riskLevel);

        sendEmail(to, subject, body,
                NotificationLog.NotificationType.HIGH_RISK_VENDOR_ALERT, null, null);
    }

    public void sendIncidentAlert(String to, String vendorName,
                                   String incidentTitle, String severity) {
        String subject = String.format("Vendor Incident Reported - %s [%s]", vendorName, severity);
        String body = String.format("""
                VENDOR INCIDENT REPORT
                ──────────────────────
                Vendor:   %s
                Incident: %s
                Severity: %s
                
                A new incident has been reported for this vendor.
                Please review and take appropriate action in the VRM Platform.
                """, vendorName, incidentTitle, severity);

        sendEmail(to, subject, body,
                NotificationLog.NotificationType.INCIDENT_REPORTED, null, null);
    }
}
