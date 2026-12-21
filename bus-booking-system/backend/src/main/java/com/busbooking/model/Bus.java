package com.busbooking.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "buses")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Bus {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String busName;

    @Column(unique = true, nullable = false)
    private String busNumber;

    @Enumerated(EnumType.STRING)
    private BusType busType;

    private String fromCity;
    private String toCity;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private int totalSeats;
    private int availableSeats;
    private double pricePerSeat;

    @Enumerated(EnumType.STRING)
    private BusStatus status = BusStatus.ACTIVE;

    private LocalDateTime createdAt = LocalDateTime.now();

    public enum BusType { AC, NON_AC, SLEEPER, SEMI_SLEEPER }
    public enum BusStatus { ACTIVE, INACTIVE }
}
