package com.flightbooking.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class BookFlightRequest {

    @NotBlank
    @JsonProperty("Flight_id")
    private String flightId;
    @NotBlank
    @JsonProperty("User_id")
    private String userId;
    @NotEmpty
    @JsonProperty("Seat_ids")
    private List<String> seatIds;
    @NotNull
    @JsonProperty("Amount")
    private Double amount;

    public String getFlightId() {
        return flightId;
    }

    public void setFlightId(String flightId) {
        this.flightId = flightId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public List<String> getSeatIds() {
        return seatIds;
    }

    public void setSeatIds(List<String> seatIds) {
        this.seatIds = seatIds;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }
}
