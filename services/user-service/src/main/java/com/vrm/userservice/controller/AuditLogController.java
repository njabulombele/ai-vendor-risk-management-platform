package com.vrm.userservice.controller;

import com.vrm.userservice.domain.entity.AuditLog;
import com.vrm.userservice.domain.repository.AuditLogRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/audit-logs")
@RequiredArgsConstructor
@Tag(name = "Audit Logs", description = "Immutable audit trail of all platform actions")
@SecurityRequirement(name = "bearerAuth")
public class AuditLogController {

    private final AuditLogRepository auditLogRepository;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE_OFFICER')")
    @Operation(summary = "Get all audit logs (Admin / Compliance Officer)")
    public ResponseEntity<Page<AuditLog>> getAllLogs(Pageable pageable) {
        return ResponseEntity.ok(auditLogRepository.findAll(pageable));
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get audit logs for a specific user")
    public ResponseEntity<Page<AuditLog>> getLogsByUser(
            @PathVariable String userId,
            Pageable pageable) {
        return ResponseEntity.ok(
                auditLogRepository.findByActorIdOrderByCreatedAtDesc(userId, pageable));
    }

    @GetMapping("/resource/{resourceType}")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE_OFFICER')")
    @Operation(summary = "Get audit logs by resource type")
    public ResponseEntity<Page<AuditLog>> getLogsByResourceType(
            @PathVariable String resourceType,
            Pageable pageable) {
        return ResponseEntity.ok(
                auditLogRepository.findByResourceTypeOrderByCreatedAtDesc(resourceType, pageable));
    }
}
