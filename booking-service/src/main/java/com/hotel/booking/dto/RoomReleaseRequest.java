package com.hotel.booking.dto;

public class RoomReleaseRequest {
    private String correlationId;

    // Геттеры и сеттеры
    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }
}