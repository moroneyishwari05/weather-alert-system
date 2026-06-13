package com.example.weather.service;

import com.example.weather.entity.Location;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "weather.scheduler.enabled", havingValue = "true")
public class WeatherRefreshScheduler {

    private final LocationService locationService;
    private final WeatherService weatherService;

    public WeatherRefreshScheduler(LocationService locationService, WeatherService weatherService) {
        this.locationService = locationService;
        this.weatherService = weatherService;
    }

    @Scheduled(fixedRateString = "${weather.scheduler.fixed-rate-ms}")
    public void refreshSavedLocations() {
        List<Location> locations = locationService.getAllLocationEntities();
        for (Location location : locations) {
            weatherService.refreshCurrentWeather(location.getCity());
        }
    }
}
