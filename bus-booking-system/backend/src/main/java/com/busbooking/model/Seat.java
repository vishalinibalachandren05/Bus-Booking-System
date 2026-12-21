package com.busbooking.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "seats")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Seat {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "bus_id", nullable = false)
    private Bus bus;

    private String seatNumber;

    @Enumerated(EnumType.STRING)
    private SeatType seatType = SeatType.WINDOW;

    @Enumerated(EnumType.STRING)
    private SeatStatus status = SeatStatus.AVAILABLE;

    public enum SeatType { WINDOW, AISLE, MIDDLE }
    public enum SeatStatus { AVAILABLE, BOOKED, BLOCKED }
}
