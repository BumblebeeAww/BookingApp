package com.hotel.booking.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "bookings")
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long roomId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String correlationId;

    @Enumerated(EnumType.STRING)
    private Status status;

    public enum Status {
        PENDING, CONFIRMED, CANCELLED
    }

    public Booking() {}

    public Booking(Long roomId, LocalDate startDate, LocalDate endDate, String correlationId, Status status) {
        this.roomId = roomId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.correlationId = correlationId;
        this.status = status;
    }

    public Long getId() { return id; }
    public Long getRoomId() { return roomId; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public String getCorrelationId() { return correlationId; }
    public Status getStatus() { return status; }

    public void setId(Long id) { this.id = id; }
    public void setRoomId(Long roomId) { this.roomId = roomId; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }
    public void setStatus(Status status) { this.status = status; }
}