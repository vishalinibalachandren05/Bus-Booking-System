package com.busbooking.service;

import com.busbooking.model.Bus;
import com.busbooking.model.Seat;
import com.busbooking.repository.BusRepository;
import com.busbooking.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BusService {
    private final BusRepository busRepository;
    private final SeatRepository seatRepository;

    public List<Bus> searchBuses(String from, String to, String date) {
        LocalDateTime dateTime = LocalDateTime.parse(date + "T00:00:00");
        return busRepository.searchBuses(from, to, dateTime);
    }

    public List<Seat> getSeatsByBusId(Long busId) {
        return seatRepository.findByBusId(busId);
    }

    @Transactional
    public Bus addBus(Bus bus) {
        Bus saved = busRepository.save(bus);
        generateSeats(saved);
        return saved;
    }

    private void generateSeats(Bus bus) {
        List<Seat> seats = new ArrayList<>();
        for (int i = 1; i <= bus.getTotalSeats(); i++) {
            Seat seat = Seat.builder()
                    .bus(bus)
                    .seatNumber("S" + i)
                    .seatType(i % 3 == 0 ? Seat.SeatType.MIDDLE :
                              i % 2 == 0 ? Seat.SeatType.AISLE : Seat.SeatType.WINDOW)
                    .status(Seat.SeatStatus.AVAILABLE)
                    .build();
            seats.add(seat);
        }
        seatRepository.saveAll(seats);
    }

    @Transactional
    public void resetSeats(Long busId) {
        List<Seat> seats = seatRepository.findByBusId(busId);
        seats.forEach(s -> s.setStatus(Seat.SeatStatus.AVAILABLE));
        seatRepository.saveAll(seats);

        Bus bus = busRepository.findById(busId)
                .orElseThrow(() -> new RuntimeException("Bus not found"));
        bus.setAvailableSeats(bus.getTotalSeats());
        busRepository.save(bus);
    }

    public Bus updateBus(Long id, Map<String, Object> updates) {
        Bus bus = busRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bus not found"));
        if (updates.containsKey("busName")) bus.setBusName((String) updates.get("busName"));
        if (updates.containsKey("pricePerSeat"))
            bus.setPricePerSeat(Double.parseDouble(updates.get("pricePerSeat").toString()));
        if (updates.containsKey("status"))
            bus.setStatus(Bus.BusStatus.valueOf((String) updates.get("status")));
        return busRepository.save(bus);
    }

    public List<Bus> getAllBuses() {
        return busRepository.findAll();
    }

    public void deleteBus(Long id) {
        busRepository.deleteById(id);
    }
}
