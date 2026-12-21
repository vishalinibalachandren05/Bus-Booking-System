package com.busbooking.service;

import com.busbooking.dto.BookingRequest;
import com.busbooking.model.*;
import com.busbooking.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingService {
    private final BookingRepository bookingRepository;
    private final BusRepository busRepository;
    private final SeatRepository seatRepository;
    private final UserRepository userRepository;

    @Transactional
    public Booking createBooking(String userEmail, BookingRequest req) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Bus bus = busRepository.findById(req.getBusId())
                .orElseThrow(() -> new RuntimeException("Bus not found"));

        List<Seat> seats = seatRepository.findAllById(req.getSeatIds());
        for (Seat seat : seats) {
            if (seat.getStatus() != Seat.SeatStatus.AVAILABLE)
                throw new RuntimeException("Seat " + seat.getSeatNumber() + " is not available");
        }

        // Lock seats
        seats.forEach(s -> s.setStatus(Seat.SeatStatus.BOOKED));
        seatRepository.saveAll(seats);

        // Update available seats
        bus.setAvailableSeats(bus.getAvailableSeats() - seats.size());
        busRepository.save(bus);

        String seatIds = req.getSeatIds().stream()
                .map(String::valueOf).collect(Collectors.joining(","));
        String passengerNames = String.join(",", req.getPassengerNames());
        String passengerAges = req.getPassengerAges().stream()
                .map(String::valueOf).collect(Collectors.joining(","));

        double total = bus.getPricePerSeat() * seats.size();

        Booking booking = Booking.builder()
                .bookingRef("BUS" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .user(user)
                .bus(bus)
                .seatIds(seatIds)
                .passengerNames(passengerNames)
                .passengerAges(passengerAges)
                .fromCity(bus.getFromCity())
                .toCity(bus.getToCity())
                .journeyDate(req.getJourneyDate())
                .totalAmount(total)
                .status(Booking.BookingStatus.PENDING)
                .build();

        return bookingRepository.save(booking);
    }

    public List<Booking> getUserBookings(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return bookingRepository.findByUserId(user.getId());
    }

    @Transactional
    public Booking cancelBooking(Long bookingId, String email) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (!booking.getUser().getEmail().equals(email))
            throw new RuntimeException("Unauthorized");
        if (booking.getStatus() == Booking.BookingStatus.CANCELLED)
            throw new RuntimeException("Already cancelled");

        // Free seats
        String[] seatIdArr = booking.getSeatIds().split(",");
        for (String sid : seatIdArr) {
            seatRepository.findById(Long.parseLong(sid)).ifPresent(s -> {
                s.setStatus(Seat.SeatStatus.AVAILABLE);
                seatRepository.save(s);
            });
        }

        Bus bus = booking.getBus();
        bus.setAvailableSeats(bus.getAvailableSeats() + seatIdArr.length);
        busRepository.save(bus);

        booking.setStatus(Booking.BookingStatus.CANCELLED);
        return bookingRepository.save(booking);
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }
}
