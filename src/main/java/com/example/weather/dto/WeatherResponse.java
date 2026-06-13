package com.example.weather.dto;

import java.time.LocalDateTime;

public class WeatherResponse {

    private String city;
    private String country;
    private double temperature;
    private int humidity;
    private double windSpeed;
    private int pressure;
    private String condition;
    private LocalDateTime recordedAt;
    private boolean cached;

    public WeatherResponse(String city, String country, double temperature, int humidity,
                           double windSpeed, int pressure, String condition,
                           LocalDateTime recordedAt, boolean cached) {
        this.city = city;
        this.country = country;
        this.temperature = temperature;
        this.humidity = humidity;
        this.windSpeed = windSpeed;
        this.pressure = pressure;
        this.condition = condition;
        this.recordedAt = recordedAt;
        this.cached = cached;
    }

    public String getCity() {
        return city;
    }

    public String getCountry() {
        return country;
    }

    public double getTemperature() {
        return temperature;
    }

    public int getHumidity() {
        return humidity;
    }

    public double getWindSpeed() {
        return windSpeed;
    }

    public int getPressure() {
        return pressure;
    }

    public String getCondition() {
        return condition;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public boolean isCached() {
        return cached;
    }
}
