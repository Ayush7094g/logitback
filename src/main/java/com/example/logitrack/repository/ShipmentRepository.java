package com.example.logitrack.repository;

import com.example.logitrack.entity.Shipment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ShipmentRepository extends JpaRepository<Shipment, Long> {
    // Find all shipments assigned to a specific driver
    List<Shipment> findByDriverId(Long driverId);
    
    // Find shipment by tracking number
    Optional<Shipment> findByTrackingNumber(String trackingNumber);
}