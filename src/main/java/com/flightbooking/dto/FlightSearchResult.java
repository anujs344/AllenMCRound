package com.flightbooking.dto;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** Flight search payload with seats read from the store (current availability). */
public class FlightSearchResult {

    private String id;
    private String source;
    private String destination;
    private Instant startTime;
    private Instant endTime;
    private String regex;
    private String metaData;
    private final List<SeatSearchDto> seats = new ArrayList<>();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public void setStartTime(Instant startTime) {
        this.startTime = startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public void setEndTime(Instant endTime) {
        this.endTime = endTime;
    }

    public String getRegex() {
        return regex;
    }

    public void setRegex(String regex) {
        this.regex = regex;
    }

    public String getMetaData() {
        return metaData;
    }

    public void setMetaData(String metaData) {
        this.metaData = metaData;
    }

    public List<SeatSearchDto> getSeats() {
        return seats;
    }
}
