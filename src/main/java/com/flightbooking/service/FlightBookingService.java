package com.flightbooking.service;

import com.flightbooking.dto.AddFlightRequest;
import com.flightbooking.dto.BookFlightRequest;
import com.flightbooking.dto.FlightSearchResult;
import com.flightbooking.dto.SeatSearchDto;
import com.flightbooking.model.*;
import com.flightbooking.repository.InMemoryStore;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

@Service
public class FlightBookingService {

    private static final int DEFAULT_SEAT_COUNT = 10;

    private final InMemoryStore store;
    private final ConcurrentHashMap<String, ReentrantLock> flightLocks = new ConcurrentHashMap<>();

    public FlightBookingService(InMemoryStore store) {
        this.store = store;
    }

    public Flight addFlight(AddFlightRequest req) {
        if (store.getFlight(req.getId()).isPresent()) {
            throw new IllegalArgumentException("Flight already exists: " + req.getId());
        }
        Instant start = Instant.parse(req.getStartTime().trim());
        Instant end = Instant.parse(req.getEndTime().trim());

        Flight flight = new Flight();
        flight.setId(req.getId());
        flight.setSource(req.getSource());
        flight.setDestination(req.getDestination());
        flight.setStartTime(start);
        flight.setEndTime(end);
        flight.setMetaData(req.getMetaData());
        flight.setRegex(null);

        int seatCount = DEFAULT_SEAT_COUNT;
        if (req.getMetaData() != null && req.getMetaData().contains("seatCount=")) {
            try {
                String part = req.getMetaData().substring(req.getMetaData().indexOf("seatCount=") + "seatCount=".length());
                int endIdx = part.indexOf(',');
                String num = endIdx > 0 ? part.substring(0, endIdx) : part;
                seatCount = Math.max(1, Math.min(500, Integer.parseInt(num.trim())));
            } catch (Exception ignored) {
                seatCount = DEFAULT_SEAT_COUNT;
            }
        }

        for (int i = 1; i <= seatCount; i++) {
            String seatId = req.getId() + "-S" + i;
            Seat seat = new Seat();
            seat.setId(seatId);
            seat.setName("S" + i);
            seat.setFlightId(req.getId());
            seat.setStatus(Seat.Status.AVAILABLE);
            store.putSeat(seat);
            flight.getSeatIds().add(seatId);
        }

        store.putFlight(flight);
        return flight;
    }

    public List<FlightSearchResult> searchFlights(String startLocation, String endLocation, String startTime, String endTime) {
        Instant rangeStart = startTime != null && !startTime.isBlank() ? Instant.parse(startTime.trim()) : null;
        Instant rangeEnd = endTime != null && !endTime.isBlank() ? Instant.parse(endTime.trim()) : null;

        return store.allFlights().stream()
                .filter(f -> startLocation == null || startLocation.isBlank() || f.getSource().equalsIgnoreCase(startLocation.trim()))
                .filter(f -> endLocation == null || endLocation.isBlank() || f.getDestination().equalsIgnoreCase(endLocation.trim()))
                .filter(f -> rangeStart == null || !f.getEndTime().isBefore(rangeStart))
                .filter(f -> rangeEnd == null || !f.getStartTime().isAfter(rangeEnd))
                .map(this::toSearchResult)
                .collect(Collectors.toList());
    }

    private FlightSearchResult toSearchResult(Flight f) {
        FlightSearchResult r = new FlightSearchResult();
        r.setId(f.getId());
        r.setSource(f.getSource());
        r.setDestination(f.getDestination());
        r.setStartTime(f.getStartTime());
        r.setEndTime(f.getEndTime());
        r.setRegex(f.getRegex());
        r.setMetaData(f.getMetaData());
        for (String seatId : f.getSeatIds()) {
              store.getSeat(seatId).ifPresent(seat ->
                    r.getSeats().add(new SeatSearchDto(seat.getId(), seat.getName(), seat.getStatus().name())));
        }
        return r;
    }

    public Order bookFlight(BookFlightRequest req) {
        store.getUser(req.getUserId()).orElseThrow(() -> new IllegalArgumentException("User not found"));

        ReentrantLock lock = flightLocks.computeIfAbsent(req.getFlightId(), k -> new ReentrantLock());
        lock.lock();
        try {
            Flight flight = store.getFlight(req.getFlightId()).orElseThrow(() -> new IllegalArgumentException("Flight not found"));

            List<Seat> toBook = new ArrayList<>();
            for (String seatId : req.getSeatIds()) {
                Seat seat = store.getSeat(seatId).orElseThrow(() -> new IllegalArgumentException("Seat not found: " + seatId));
                if (!req.getFlightId().equals(seat.getFlightId())) {
                    throw new IllegalArgumentException("Seat " + seatId + " does not belong to flight");
                }
                if (seat.getStatus() != Seat.Status.AVAILABLE) {
                    throw new IllegalStateException("Seat already booked: " + seatId);
                }
                toBook.add(seat);
            }
            

            for (Seat seat : toBook) {
                seat.setStatus(Seat.Status.BOOKED);
            }

            String bookingId = "B-" + UUID.randomUUID();
            Booking booking = new Booking();
            booking.setId(bookingId);
            booking.setFlightId(req.getFlightId());
            booking.setUserId(req.getUserId());
            booking.setSeatId(String.join(",", req.getSeatIds()));
            store.putBooking(booking);

            String orderId = "O-" + UUID.randomUUID();
            Order order = new Order();
            order.setId(orderId);
            order.setBookingId(bookingId);
            order.setUserId(req.getUserId());
            order.setAmount(req.getAmount());
            order.setStatus(Order.Status.CONFIRMED);
            store.putOrder(order);
            return order;
        } finally {
            lock.unlock();
        }
    }
}
