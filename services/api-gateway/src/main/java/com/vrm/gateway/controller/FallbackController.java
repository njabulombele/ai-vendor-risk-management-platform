package com.vrm.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Circuit breaker fallback controller.
 * Returns a graceful degraded response when a service is unavailable.
 */
@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @GetMapping("/user-service")
    public ResponseEntity<Map<String, Object>> userServiceFallback() {
        return fallback("user-service");
    }

    @GetMapping("/vendor-service")
    public ResponseEntity<Map<String, Object>> vendorServiceFallback() {
        return fallback("vendor-service");
    }

    @GetMapping("/document-service")
    public ResponseEntity<Map<String, Object>> documentServiceFallback() {
        return fallback("document-service");
    }

    @GetMapping("/ai-service")
    public ResponseEntity<Map<String, Object>> aiServiceFallback() {
        return fallback("ai-service");
    }

    private ResponseEntity<Map<String, Object>> fallback(String service) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                "status", 503,
                "error", "Service Unavailable",
                "message", service + " is temporarily unavailable. Please try again shortly.",
                "timestamp", LocalDateTime.now().toString()
        ));
    }
}
