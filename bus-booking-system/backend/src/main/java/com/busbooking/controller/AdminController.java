package com.busbooking.controller;

import com.busbooking.model.Bus;
import com.busbooking.service.BookingService;
import com.busbooking.service.BusService;
import com.busbooking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final BusService busService;
    private final BookingService bookingService;
    private final UserRepository userRepository;

    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard() {
        Map<String, Object> stats = Map.of(
            "totalBuses", busService.getAllBuses().size(),
            "totalUsers", userRepository.count(),
            "totalBookings", bookingService.getAllBookings().size()
        );
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/buses")
    public ResponseEntity<?> getAllBuses() {
        return ResponseEntity.ok(busService.getAllBuses());
    }

    @PostMapping("/buses")
    public ResponseEntity<?> addBus(@RequestBody Bus bus) {
        try {
            return ResponseEntity.ok(busService.addBus(bus));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/buses/{id}")
    public ResponseEntity<?> updateBus(@PathVariable Long id,
                                        @RequestBody Map<String, Object> updates) {
        try {
            return ResponseEntity.ok(busService.updateBus(id, updates));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/buses/{id}")
    public ResponseEntity<?> deleteBus(@PathVariable Long id) {
        busService.deleteBus(id);
        return ResponseEntity.ok(Map.of("message", "Bus deleted"));
    }

    @PostMapping("/buses/{id}/reset-seats")
    public ResponseEntity<?> resetSeats(@PathVariable Long id) {
        busService.resetSeats(id);
        return ResponseEntity.ok(Map.of("message", "Seats reset successfully"));
    }

    @GetMapping("/bookings")
    public ResponseEntity<?> getAllBookings() {
        return ResponseEntity.ok(bookingService.getAllBookings());
    }

    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }
}
