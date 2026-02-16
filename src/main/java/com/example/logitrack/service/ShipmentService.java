package com.example.logitrack.service;

import com.example.logitrack.entity.Shipment;
import com.example.logitrack.entity.ShipmentLog;
import com.example.logitrack.entity.ShipmentStatus;
import com.example.logitrack.entity.User;
import com.example.logitrack.exception.ResourceNotFoundException;
import com.example.logitrack.repository.ShipmentLogRepository;
import com.example.logitrack.repository.ShipmentRepository;
import com.example.logitrack.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ShipmentService {

    @Autowired
    private ShipmentRepository shipmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ShipmentLogRepository shipmentLogRepository;

    // Create Shipment
    public Shipment createShipment(Shipment shipment, User currentUser) {
        // Validate tracking number format
        if (shipment.getTrackingNumber() == null || !shipment.getTrackingNumber().matches("^[A-Z]{3}-[0-9]{10}$")) {
            throw new RuntimeException("Invalid tracking number format. Must be XXX-0000000000 (3 letters, dash, 10 digits)");
        }

        // Check if tracking number already exists
        if (shipmentRepository.findByTrackingNumber(shipment.getTrackingNumber()).isPresent()) {
            throw new RuntimeException("Tracking number already exists: " + shipment.getTrackingNumber());
        }

        shipment.setStatus(ShipmentStatus.CREATED);
        shipment.setCreatedAt(LocalDateTime.now());

        Shipment savedShipment = shipmentRepository.save(shipment);

        // Log creation
        logChange(savedShipment, null, ShipmentStatus.CREATED, currentUser, "Shipment created");

        return savedShipment;
    }

    // Assign Driver
    public Shipment assignDriver(Long shipmentId, Long driverId, User currentUser) {
        Shipment shipment = getShipmentById(shipmentId);
        User driver = userRepository.findById(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with id: " + driverId));

        if (!"DRIVER".equalsIgnoreCase(driver.getRole())) {
            throw new RuntimeException("User is not a Driver");
        }

        ShipmentStatus oldStatus = shipment.getStatus();
        shipment.setDriver(driver);
        shipment.setStatus(ShipmentStatus.ASSIGNED);

        Shipment updated = shipmentRepository.save(shipment);
        logChange(updated, oldStatus, ShipmentStatus.ASSIGNED, currentUser, "Assigned to driver: " + driver.getName());

        return updated;
    }

    // Update Status (State Machine with Validation)
    public Shipment updateStatus(Long shipmentId, ShipmentStatus newStatus, User currentUser, String remarks) {
        Shipment shipment = getShipmentById(shipmentId);
        ShipmentStatus currentStatus = shipment.getStatus();

        // Validate state transition
        validateStateTransition(currentStatus, newStatus);

        shipment.setStatus(newStatus);
        Shipment updated = shipmentRepository.save(shipment);

        logChange(updated, currentStatus, newStatus, currentUser, remarks);

        return updated;
    }

    private void validateStateTransition(ShipmentStatus current, ShipmentStatus next) {
        if (current == next) {
            return; // No change
        }

        switch (current) {
            case CREATED:
                if (next != ShipmentStatus.ASSIGNED && next != ShipmentStatus.CANCELLED) {
                    throw new RuntimeException("From CREATED, can only move to ASSIGNED or CANCELLED");
                }
                break;
            case ASSIGNED:
                if (next != ShipmentStatus.ACCEPTED && next != ShipmentStatus.CANCELLED) {
                    throw new RuntimeException("From ASSIGNED, can only move to ACCEPTED or CANCELLED");
                }
                break;
            case ACCEPTED:
                if (next != ShipmentStatus.PICKED_UP && next != ShipmentStatus.CANCELLED) {
                    throw new RuntimeException("From ACCEPTED, can only move to PICKED_UP or CANCELLED");
                }
                break;
            case PICKED_UP:
                if (next != ShipmentStatus.IN_TRANSIT && next != ShipmentStatus.FAILED) {
                    throw new RuntimeException("From PICKED_UP, can only move to IN_TRANSIT or FAILED");
                }
                break;
            case IN_TRANSIT:
                if (next != ShipmentStatus.DELIVERED && next != ShipmentStatus.FAILED) {
                    throw new RuntimeException("From IN_TRANSIT, can only move to DELIVERED or FAILED");
                }
                break;
            case DELIVERED:
            case FAILED:
            case CANCELLED:
                throw new RuntimeException("Cannot change status from terminal state: " + current);
            default:
                throw new RuntimeException("Invalid status transition");
        }
    }

    // Cancel shipment (only if not delivered)
    public Shipment cancelShipment(Long shipmentId, User currentUser, String reason) {
        Shipment shipment = getShipmentById(shipmentId);
        
        if (shipment.getStatus() == ShipmentStatus.DELIVERED) {
            throw new RuntimeException("Cannot cancel delivered shipment");
        }
        if (shipment.getStatus() == ShipmentStatus.CANCELLED) {
            throw new RuntimeException("Shipment already cancelled");
        }

        ShipmentStatus oldStatus = shipment.getStatus();
        shipment.setStatus(ShipmentStatus.CANCELLED);
        Shipment updated = shipmentRepository.save(shipment);
        
        logChange(updated, oldStatus, ShipmentStatus.CANCELLED, currentUser, reason);

        return updated;
    }

    // Getters
    public List<Shipment> getAllShipments() {
        return shipmentRepository.findAll();
    }

    public Shipment getShipmentById(Long id) {
        return shipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found with id: " + id));
    }

    public List<Shipment> getShipmentsByDriver(Long driverId) {
        return shipmentRepository.findByDriverId(driverId);
    }

    // Helper to log changes
    private void logChange(Shipment shipment, ShipmentStatus oldStatus, ShipmentStatus newStatus, User updatedBy, String remarks) {
        ShipmentLog log = new ShipmentLog(shipment, oldStatus, newStatus, updatedBy, remarks);
        shipmentLogRepository.save(log);
    }

    // Get shipment logs
    public List<ShipmentLog> getShipmentLogs(Long shipmentId) {
        return shipmentLogRepository.findByShipmentId(shipmentId);
    }
}