package com.example.logitrack.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "users")
@Data
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, length = 20)
    private String role; // ADMIN, MANAGER, DRIVER

    @Column(nullable = false)
    private Boolean enabled;

    @PrePersist
    public void prePersist() {
        if (enabled == null) {
            enabled = true;
        }
    }
}