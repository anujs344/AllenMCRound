package com.flightbooking.controller;

import com.flightbooking.dto.AddFlightRequest;
import com.flightbooking.dto.BookFlightRequest;
import com.flightbooking.dto.FlightSearchResult;
import com.flightbooking.model.Flight;
import com.flightbooking.model.Order;
import com.flightbooking.service.FlightBookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

@RestController
public class FlightController {

    private final FlightBookingService service;

    public FlightController(FlightBookingService service) {
        this.service = service;
    }

    @PostMapping("/add/Flight")
    public ResponseEntity<?> addFlight(@Valid @RequestBody AddFlightRequest body) {
        try {
            Flight f = service.addFlight(body);
            return ResponseEntity.ok(Map.of(
                    "id", f.getId(),
                    "Seats", f.getSeatIds().size(),
                    "source", f.getSource(),
                    "destination", f.getDestination(),
                    "Start_time", f.getStartTime().toString(),
                    "End_time", f.getEndTime().toString(),
                    "MetaData", f.getMetaData() != null ? f.getMetaData() : ""
            ));
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid Start_time or End_time (use ISO-8601 instant, e.g. 2026-06-01T10:00:00Z)"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/get/flight")
    public ResponseEntity<?> searchFlight(
            @RequestParam(value = "Start_location", required = false) String startLocation,
            @RequestParam(value = "End_location", required = false) String endLocation,
            @RequestParam(value = "Start_time", required = false) String startTime,
            @RequestParam(value = "end_time", required = false) String endTime) {
        try {
            List<FlightSearchResult> list = service.searchFlights(startLocation, endLocation, startTime, endTime);
            return ResponseEntity.ok(list);
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid Start_time or end_time"));
        }
    }

    @PostMapping("/flight/book")
    public ResponseEntity<?> bookFlight(@Valid @RequestBody BookFlightRequest body) {
        try {
            Order order = service.bookFlight(body);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "id", order.getId(),
                    "Order_id", order.getId(),
                    "Booking_id", order.getBookingId(),
                    "Status", order.getStatus().name(),
                    "User_id", order.getUserId(),
                    "Amount", order.getAmount()
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        }
    }
}
