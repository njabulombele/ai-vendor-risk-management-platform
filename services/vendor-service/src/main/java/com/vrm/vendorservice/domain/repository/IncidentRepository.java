package com.vrm.vendorservice.domain.repository;

import com.vrm.vendorservice.domain.entity.Incident;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IncidentRepository extends JpaRepository<Incident, String> {

    Page<Incident> findByVendorId(String vendorId, Pageable pageable);

    Page<Incident> findBySeverity(Incident.Severity severity, Pageable pageable);

    Page<Incident> findByStatus(Incident.IncidentStatus status, Pageable pageable);

    @Query("SELECT i.severity, COUNT(i) FROM Incident i GROUP BY i.severity")
    List<Object[]> countBySeverity();

    long countByVendorId(String vendorId);

    List<Incident> findByVendorIdAndStatus(String vendorId, Incident.IncidentStatus status);
}
