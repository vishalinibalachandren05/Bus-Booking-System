package com.busbooking.repository;

import com.busbooking.model.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, Long> {
    List<Seat> findByBusId(Long busId);
    List<Seat> findByBusIdAndStatus(Long busId, Seat.SeatStatus status);
    void deleteByBusId(Long busId);
}
