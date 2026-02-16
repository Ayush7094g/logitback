package com.example.logitrack.controller;

import com.example.logitrack.entity.Shipment;
import com.example.logitrack.entity.ShipmentStatus;
import com.example.logitrack.entity.User;
import com.example.logitrack.service.ShipmentService;
import com.example.logitrack.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private ShipmentService shipmentService;

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PostMapping("/users")
    public ResponseEntity<User> createUser(@RequestBody User user) {
        return ResponseEntity.ok(userService.createUser(user));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User user) {
        return ResponseEntity.ok(userService.updateUser(id, user));
    }

    @PatchMapping("/users/{id}/disable")
    public ResponseEntity<User> disableUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.disableUser(id));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        List<Shipment> allShipments = shipmentService.getAllShipments();
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userService.getAllUsers().size());
        stats.put("totalShipments", allShipments.size());
        stats.put("drivers", userService.getUsersByRole("DRIVER").size());
        stats.put("delivered", allShipments.stream().filter(s -> s.getStatus() == ShipmentStatus.DELIVERED).count());
        stats.put("failed", allShipments.stream().filter(s -> s.getStatus() == ShipmentStatus.FAILED).count());
        stats.put("active", allShipments.stream().filter(s -> s.getStatus() != ShipmentStatus.DELIVERED && s.getStatus() != ShipmentStatus.FAILED && s.getStatus() != ShipmentStatus.CANCELLED).count());
        return ResponseEntity.ok(stats);
    }
}
