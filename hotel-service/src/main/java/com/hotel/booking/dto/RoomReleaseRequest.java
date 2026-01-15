package com.hotel.booking.dto;

public class RoomReleaseRequest {
    private String correlationId;

    public RoomReleaseRequest() {}

    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }
}