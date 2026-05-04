package com.flightbooking.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class Flight {

    private String id;
    private String source;
    private String destination;
    private Instant startTime;
    private Instant endTime;
    /** Optional filter / rule string from design doc */
    private String regex;
    private String metaData;
    private final List<String> seatIds = new ArrayList<>();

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

    public List<String> getSeatIds() {
        return seatIds;
    }
}
