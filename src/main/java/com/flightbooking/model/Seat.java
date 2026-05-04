package com.flightbooking.model;

public class Seat {

    public enum Status {
        AVAILABLE,
        BOOKED
    }

    private String id;
    private String name;
    private String flightId;
    private Status status = Status.AVAILABLE;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getFlightId() {
        return flightId;
    }

    public void setFlightId(String flightId) {
        this.flightId = flightId;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
}
