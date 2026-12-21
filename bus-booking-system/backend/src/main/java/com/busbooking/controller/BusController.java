package com.busbooking.controller;

import com.busbooking.service.BusService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/buses")
@RequiredArgsConstructor
public class BusController {
    private final BusService busService;

    @GetMapping("/search")
    public ResponseEntity<?> searchBuses(@RequestParam String from,
                                          @RequestParam String to,
                                          @RequestParam String date) {
        try {
            return ResponseEntity.ok(busService.searchBuses(from, to, date));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{busId}/seats")
    public ResponseEntity<?> getSeats(@PathVariable Long busId) {
        return ResponseEntity.ok(busService.getSeatsByBusId(busId));
    }
}
