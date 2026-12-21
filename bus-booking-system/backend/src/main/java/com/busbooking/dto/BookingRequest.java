package com.busbooking.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class BookingRequest {
    private Long busId;
    private List<Long> seatIds;
    private List<String> passengerNames;
    private List<Integer> passengerAges;
    private LocalDate journeyDate;
}
