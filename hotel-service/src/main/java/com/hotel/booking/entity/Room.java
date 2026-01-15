package com.hotel.booking.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "rooms")
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "hotel_id")
    private Hotel hotel;

    private String number;
    private boolean available = true;
    private Integer timesBooked = 0;

    public Room() {}

    // Геттеры
    public Long getId() { return id; }
    public Hotel getHotel() { return hotel; }
    public String getNumber() { return number; }
    public boolean isAvailable() { return available; }
    public Integer getTimesBooked() { return timesBooked; }

    // Сеттеры
    public void setId(Long id) { this.id = id; }
    public void setHotel(Hotel hotel) { this.hotel = hotel; }
    public void setNumber(String number) { this.number = number; }
    public void setAvailable(boolean available) { this.available = available; }
    public void setTimesBooked(Integer timesBooked) { this.timesBooked = timesBooked; }
}