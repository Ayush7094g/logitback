package com.example.logitrack.controller;

import com.example.logitrack.entity.Shipment;
import com.example.logitrack.entity.ShipmentLog;
import com.example.logitrack.entity.ShipmentStatus;
import com.example.logitrack.entity.User;
import com.example.logitrack.service.AuthService;
import com.example.logitrack.service.ShipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/shipments")
@CrossOrigin(origins = "*")
public class ShipmentController {

    @Autowired
    private ShipmentService shipmentService;

    @Autowired
    private AuthService authService;

    // 1. Create a Shipment (Manager Only)
    @PostMapping
    public ResponseEntity<Shipment> createShipment(@RequestBody Shipment shipment, Authentication auth) {
        User currentUser = authService.getCurrentUser(auth.getName());
        return ResponseEntity.ok(shipmentService.createShipment(shipment, currentUser));
    }

    // 2. Get All Shipments (Admin/Manager)
    @GetMapping
    public ResponseEntity<List<Shipment>> getAllShipments() {
        return ResponseEntity.ok(shipmentService.getAllShipments());
    }

    // 3. Get Shipment by ID
    @GetMapping("/{id}")
    public ResponseEntity<Shipment> getShipmentById(@PathVariable Long id) {
        return ResponseEntity.ok(shipmentService.getShipmentById(id));
    }

    // 4. Update Shipment Status
    @PatchMapping("/{id}/status")
    public ResponseEntity<Shipment> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request,
            Authentication auth) {
        User currentUser = authService.getCurrentUser(auth.getName());
        ShipmentStatus status = ShipmentStatus.valueOf(request.get("status"));
        String remarks = request.getOrDefault("remarks", "");
        return ResponseEntity.ok(shipmentService.updateStatus(id, status, currentUser, remarks));
    }

    // 5. Assign Driver (Manager Only)
    @PatchMapping("/{id}/assign")
    public ResponseEntity<Shipment> assignDriver(
            @PathVariable Long id,
            @RequestParam Long driverId,
            Authentication auth) {
        User currentUser = authService.getCurrentUser(auth.getName());
        return ResponseEntity.ok(shipmentService.assignDriver(id, driverId, currentUser));
    }

    // 6. Get Shipments for specific driver (Driver Dashboard)
    @GetMapping("/driver/{driverId}")
    public ResponseEntity<List<Shipment>> getDriverShipments(@PathVariable Long driverId) {
        return ResponseEntity.ok(shipmentService.getShipmentsByDriver(driverId));
    }

    // 7. Cancel Shipment (Manager Only)
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<Shipment> cancelShipment(
            @PathVariable Long id,
            @RequestBody Map<String, String> request,
            Authentication auth) {
        User currentUser = authService.getCurrentUser(auth.getName());
        String reason = request.getOrDefault("reason", "No reason provided");
        return ResponseEntity.ok(shipmentService.cancelShipment(id, currentUser, reason));
    }

    // 8. Get Shipment Logs
    @GetMapping("/{id}/logs")
    public ResponseEntity<List<ShipmentLog>> getShipmentLogs(@PathVariable Long id) {
        return ResponseEntity.ok(shipmentService.getShipmentLogs(id));
    }
}