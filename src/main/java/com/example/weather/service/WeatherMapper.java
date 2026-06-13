package com.example.weather.service;

import com.example.weather.dto.AlertResponse;
import com.example.weather.dto.ForecastResponse;
import com.example.weather.dto.LocationResponse;
import com.example.weather.dto.WeatherResponse;
import com.example.weather.entity.ForecastRecord;
import com.example.weather.entity.Location;
import com.example.weather.entity.WeatherAlert;
import com.example.weather.entity.WeatherRecord;
import org.springframework.stereotype.Component;

@Component
public class WeatherMapper {

    public WeatherResponse toWeatherResponse(WeatherRecord record, boolean cached) {
        return new WeatherResponse(
                record.getCity(),
                record.getCountry(),
                record.getTemperature(),
                record.getHumidity(),
                record.getWindSpeed(),
                record.getPressure(),
                record.getConditionText(),
                record.getRecordedAt(),
                cached
        );
    }

    public ForecastResponse toForecastResponse(ForecastRecord record) {
        return new ForecastResponse(
                record.getCity(),
                record.getCountry(),
                record.getForecastTime(),
                record.getTemperature(),
                record.getHumidity(),
                record.getWindSpeed(),
                record.getConditionText()
        );
    }

    public AlertResponse toAlertResponse(WeatherAlert alert) {
        return new AlertResponse(
                alert.getId(),
                alert.getCity(),
                alert.getAlertType(),
                alert.getSeverity(),
                alert.getMessage(),
                alert.isActive(),
                alert.getCreatedAt()
        );
    }

    public LocationResponse toLocationResponse(Location location) {
        return new LocationResponse(
                location.getId(),
                location.getCity(),
                location.getCountry(),
                location.getCreatedAt()
        );
    }
}
