package com.busbooking.repository;

import com.busbooking.model.Bus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDateTime;
import java.util.List;

public interface BusRepository extends JpaRepository<Bus, Long> {
    @Query("SELECT b FROM Bus b WHERE LOWER(b.fromCity) = LOWER(:from) " +
           "AND LOWER(b.toCity) = LOWER(:to) " +
           "AND DATE(b.departureTime) = DATE(:date) " +
           "AND b.status = 'ACTIVE' AND b.availableSeats > 0")
    List<Bus> searchBuses(String from, String to, LocalDateTime date);

    List<Bus> findByStatus(Bus.BusStatus status);
}
