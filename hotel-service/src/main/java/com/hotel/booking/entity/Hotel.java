package com.hotel.booking.entity;

import jakarta.persistence.*;


@Entity
@Table(name = "hotels")
public class Hotel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String address;
    private String city;
    private String country;
    private Double rating;

    public Hotel() {}

    public Hotel(String name, String address, String city, String country, Double rating) {
        this.name = name;
        this.address = address;
        this.city = city;
        this.country = country;
        this.rating = rating;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getCity() { return city; }
    public String getCountry() { return country; }
    public Double getRating() { return rating; }

    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setAddress(String address) { this.address = address; }
    public void setCity(String city) { this.city = city; }
    public void setCountry(String country) { this.country = country; }
    public void setRating(Double rating) { this.rating = rating; }
}