package com.vrm.notificationservice.domain.repository;

import com.vrm.notificationservice.domain.entity.NotificationLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationLogRepository extends JpaRepository<NotificationLog, String> {
    Page<NotificationLog> findByVendorIdOrderByCreatedAtDesc(String vendorId, Pageable pageable);
    long countBySentTrue();
    long countBySentFalse();
}
