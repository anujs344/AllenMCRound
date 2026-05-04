package com.flightbooking.repository;

import com.flightbooking.model.*;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryStore {

    private final Map<String, User> users = new ConcurrentHashMap<>();
    private final Map<String, Flight> flights = new ConcurrentHashMap<>();
    private final Map<String, Seat> seats = new ConcurrentHashMap<>();
    private final Map<String, Booking> bookings = new ConcurrentHashMap<>();
    private final Map<String, Order> orders = new ConcurrentHashMap<>();

    public void putUser(User u) {
        users.put(u.getId(), u);
    }

    public Optional<User> getUser(String id) {
        return Optional.ofNullable(users.get(id));
    }

    public void putFlight(Flight f) {
        flights.put(f.getId(), f);
    }

    public Optional<Flight> getFlight(String id) {
        return Optional.ofNullable(flights.get(id));
    }

    public List<Flight> allFlights() {
        return new ArrayList<>(flights.values());
    }

    public void putSeat(Seat s) {
        seats.put(s.getId(), s);
    }

    public Optional<Seat> getSeat(String id) {
        return Optional.ofNullable(seats.get(id));
    }

    public void putBooking(Booking b) {
        bookings.put(b.getId(), b);
    }

    public void putOrder(Order o) {
        orders.put(o.getId(), o);
    }
}
