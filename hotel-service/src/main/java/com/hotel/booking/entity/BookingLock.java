package com.hotel.booking.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "booking_locks")
public class BookingLock {

    @Id
    private String correlationId;
    private Long roomId;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDateTime lockedAt;

    public BookingLock() {}

    public BookingLock(String correlationId, Long roomId, LocalDate startDate, LocalDate endDate, LocalDateTime lockedAt) {
        this.correlationId = correlationId;
        this.roomId = roomId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.lockedAt = lockedAt;
    }

    public String getCorrelationId() { return correlationId; }
    public Long getRoomId() { return roomId; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public LocalDateTime getLockedAt() { return lockedAt; }

    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }
    public void setRoomId(Long roomId) { this.roomId = roomId; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public void setLockedAt(LocalDateTime lockedAt) { this.lockedAt = lockedAt; }
}