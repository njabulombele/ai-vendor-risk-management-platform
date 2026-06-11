package com.vrm.notificationservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ScheduledNotificationService {

    private final EmailService emailService;
    private final RestTemplate restTemplate;

    @Value("${services.document-service.url}")
    private String documentServiceUrl;

    @Value("${services.vendor-service.url}")
    private String vendorServiceUrl;

    @Value("${notification.expiry-check.days-ahead:30}")
    private int daysAhead;

    /**
     * Every day at 8am: check for expiring documents and send alerts.
     */
    @Scheduled(cron = "0 0 8 * * *")
    public void checkExpiringDocuments() {
        log.info("Running scheduled document expiry check...");
        try {
            String url = documentServiceUrl + "/api/v1/documents/expiring?daysAhead=" + daysAhead;
            List<?> expiringDocs = restTemplate.getForObject(url, List.class);
            if (expiringDocs != null) {
                log.info("Found {} documents expiring within {} days", expiringDocs.size(), daysAhead);
                for (Object doc : expiringDocs) {
                    if (doc instanceof Map<?, ?> docMap) {
                        processExpiringDocument(docMap);
                    }
                }
            }
        } catch (Exception e) {
            log.error("Failed to check expiring documents: {}", e.getMessage());
        }
    }

    /**
     * Every day at 9am: check for high-risk vendors and notify owners.
     */
    @Scheduled(cron = "0 0 9 * * *")
    public void checkHighRiskVendors() {
        log.info("Running scheduled high-risk vendor check...");
        try {
            String url = vendorServiceUrl + "/api/v1/vendors/by-risk-category?category=CRITICAL&size=50";
            Map<?, ?> response = restTemplate.getForObject(url, Map.class);
            if (response != null && response.containsKey("content")) {
                List<?> vendors = (List<?>) response.get("content");
                log.info("Found {} CRITICAL risk vendors", vendors.size());
            }
        } catch (Exception e) {
            log.error("Failed to check high-risk vendors: {}", e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void processExpiringDocument(Map<?, ?> doc) {
        try {
            String vendorName = (String) doc.get("vendorName");
            String documentType = doc.get("documentType") != null
                    ? doc.get("documentType").toString() : "UNKNOWN";
            String uploadedById = (String) doc.get("uploadedById");

            if (uploadedById != null && vendorName != null) {
                emailService.sendDocumentExpiryAlert(
                        uploadedById, vendorName, documentType, daysAhead);
            }
        } catch (Exception e) {
            log.error("Failed to process expiring document notification: {}", e.getMessage());
        }
    }
}
