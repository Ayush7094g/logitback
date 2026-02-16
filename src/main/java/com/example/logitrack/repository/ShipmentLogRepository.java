package com.example.logitrack.repository;

import com.example.logitrack.entity.ShipmentLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ShipmentLogRepository extends JpaRepository<ShipmentLog, Long> {
    List<ShipmentLog> findByShipmentId(Long shipmentId);
}