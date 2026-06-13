package com.example.weather.controller;

import com.example.weather.dto.AlertResponse;
import com.example.weather.service.AlertService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping
    public ResponseEntity<List<AlertResponse>> getActiveAlerts(
            @RequestParam(required = false) String city
    ) {
        return ResponseEntity.ok(alertService.getActiveAlerts(city));
    }
}
