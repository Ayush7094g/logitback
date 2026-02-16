package com.example.logitrack.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "shipment_logs", indexes = {
    @Index(name = "idx_shipment_id", columnList = "shipment_id")
})
@Data
public class ShipmentLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "shipment_id", nullable = false)
    private Shipment shipment;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ShipmentStatus oldStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ShipmentStatus newStatus;

    @ManyToOne
    @JoinColumn(name = "updated_by")
    private User updatedBy;

    @Column(length = 500)
    private String remarks;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    public ShipmentLog() {}

    public ShipmentLog(Shipment shipment, ShipmentStatus oldStatus, ShipmentStatus newStatus, User updatedBy, String remarks) {
        this.shipment = shipment;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.updatedBy = updatedBy;
        this.remarks = remarks;
        this.timestamp = LocalDateTime.now();
    }
}