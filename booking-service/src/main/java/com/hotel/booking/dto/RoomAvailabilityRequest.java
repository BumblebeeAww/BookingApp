package com.hotel.booking.dto;

import java.time.LocalDate;

public class RoomAvailabilityRequest {
    private LocalDate startDate;
    private LocalDate endDate;
    private String correlationId;

    // Геттеры и сеттеры
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }
}