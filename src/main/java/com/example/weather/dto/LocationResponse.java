package com.example.weather.dto;

import java.time.LocalDateTime;

public class LocationResponse {

    private Long id;
    private String city;
    private String country;
    private LocalDateTime createdAt;

    public LocationResponse(Long id, String city, String country, LocalDateTime createdAt) {
        this.id = id;
        this.city = city;
        this.country = country;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getCity() {
        return city;
    }

    public String getCountry() {
        return country;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
