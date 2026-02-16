package com.example.logitrack.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "shipments")
@Data
public class Shipment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tracking number is required")
    @Pattern(regexp = "^[A-Z]{3}-[0-9]{10}$", message = "Tracking number must be in format: XXX-0000000000 (3 letters, dash, 10 digits)")
    @Column(unique = true, nullable = false)
    private String trackingNumber;
    private String senderName;
    private String receiverName;
    private String pickupAddress;
    private String deliveryAddress;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ShipmentStatus status;

    // Link to the Driver (User)
    @ManyToOne
    @JoinColumn(name = "driver_id")
    private User driver;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.status = ShipmentStatus.CREATED;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}