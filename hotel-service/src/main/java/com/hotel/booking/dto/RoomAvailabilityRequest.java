package com.hotel.booking.dto;

import java.time.LocalDate;

public class RoomAvailabilityRequest {
    private LocalDate startDate;
    private LocalDate endDate;
    private String correlationId;

    public RoomAvailabilityRequest() {}

    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public String getCorrelationId() { return correlationId; }

    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }
}