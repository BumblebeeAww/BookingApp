package com.hotel.booking.dto;

public class RoomDTO {
    private Long id;
    private String number;
    private Long hotelId;
    private boolean available;
    private Integer timesBooked;

    public RoomDTO() {}

    // Геттеры
    public Long getId() { return id; }
    public String getNumber() { return number; }
    public Long getHotelId() { return hotelId; }
    public boolean isAvailable() { return available; }
    public Integer getTimesBooked() { return timesBooked; }

    // Сеттеры
    public void setId(Long id) { this.id = id; }
    public void setNumber(String number) { this.number = number; }
    public void setHotelId(Long hotelId) { this.hotelId = hotelId; }
    public void setAvailable(boolean available) { this.available = available; }
    public void setTimesBooked(Integer timesBooked) { this.timesBooked = timesBooked; }
}