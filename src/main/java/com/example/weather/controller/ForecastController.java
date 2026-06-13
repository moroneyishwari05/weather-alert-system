package com.example.weather.controller;

import com.example.weather.dto.ForecastResponse;
import com.example.weather.service.ForecastService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/forecast")
public class ForecastController {

    private final ForecastService forecastService;

    public ForecastController(ForecastService forecastService) {
        this.forecastService = forecastService;
    }

    @GetMapping
    public ResponseEntity<List<ForecastResponse>> getForecast(
            @RequestParam @NotBlank @Size(min = 2, max = 80) String city
    ) {
        return ResponseEntity.ok(forecastService.getForecast(city));
    }
}
