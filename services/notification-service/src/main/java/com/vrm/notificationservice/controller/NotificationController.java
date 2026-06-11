package com.vrm.notificationservice.controller;

import com.vrm.notificationservice.domain.entity.NotificationLog;
import com.vrm.notificationservice.domain.repository.NotificationLogRepository;
import com.vrm.notificationservice.service.EmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "Notification management and email alerting")
public class NotificationController {

    private final EmailService emailService;
    private final NotificationLogRepository notificationLogRepository;

    @PostMapping("/send-document-expiry")
    @Operation(summary = "Trigger a document expiry alert")
    public ResponseEntity<Map<String, String>> sendDocumentExpiryAlert(
            @RequestBody Map<String, Object> body) {
        emailService.sendDocumentExpiryAlert(
                (String) body.get("recipientEmail"),
                (String) body.get("vendorName"),
                (String) body.get("documentType"),
                body.get("daysUntilExpiry") != null
                        ? Long.parseLong(body.get("daysUntilExpiry").toString()) : 30
        );
        return ResponseEntity.ok(Map.of("status", "queued"));
    }

    @PostMapping("/send-high-risk-alert")
    @Operation(summary = "Trigger a high-risk vendor alert")
    public ResponseEntity<Map<String, String>> sendHighRiskAlert(
            @RequestBody Map<String, Object> body) {
        emailService.sendHighRiskVendorAlert(
                (String) body.get("recipientEmail"),
                (String) body.get("vendorName"),
                Double.parseDouble(body.get("riskScore").toString()),
                (String) body.get("riskLevel")
        );
        return ResponseEntity.ok(Map.of("status", "queued"));
    }

    @PostMapping("/send-incident-alert")
    @Operation(summary = "Trigger an incident notification")
    public ResponseEntity<Map<String, String>> sendIncidentAlert(
            @RequestBody Map<String, Object> body) {
        emailService.sendIncidentAlert(
                (String) body.get("recipientEmail"),
                (String) body.get("vendorName"),
                (String) body.get("incidentTitle"),
                (String) body.get("severity")
        );
        return ResponseEntity.ok(Map.of("status", "queued"));
    }

    @GetMapping("/logs")
    @Operation(summary = "Get notification logs")
    public ResponseEntity<Page<NotificationLog>> getLogs(Pageable pageable) {
        return ResponseEntity.ok(notificationLogRepository.findAll(pageable));
    }

    @GetMapping("/stats")
    @Operation(summary = "Get notification statistics")
    public ResponseEntity<Map<String, Long>> getStats() {
        return ResponseEntity.ok(Map.of(
                "totalSent", notificationLogRepository.countBySentTrue(),
                "totalFailed", notificationLogRepository.countBySentFalse()
        ));
    }
}
