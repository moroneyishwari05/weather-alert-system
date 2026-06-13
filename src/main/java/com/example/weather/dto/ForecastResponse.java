package com.example.weather.dto;

import java.time.LocalDateTime;

public class ForecastResponse {

    private String city;
    private String country;
    private LocalDateTime forecastTime;
    private double temperature;
    private int humidity;
    private double windSpeed;
    private String condition;

    public ForecastResponse(String city, String country, LocalDateTime forecastTime,
                            double temperature, int humidity, double windSpeed, String condition) {
        this.city = city;
        this.country = country;
        this.forecastTime = forecastTime;
        this.temperature = temperature;
        this.humidity = humidity;
        this.windSpeed = windSpeed;
        this.condition = condition;
    }

    public String getCity() {
        return city;
    }

    public String getCountry() {
        return country;
    }

    public LocalDateTime getForecastTime() {
        return forecastTime;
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

    public String getCondition() {
        return condition;
    }
}
