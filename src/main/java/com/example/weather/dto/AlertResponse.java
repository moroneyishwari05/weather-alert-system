package com.example.weather.dto;

import com.example.weather.entity.AlertSeverity;
import com.example.weather.entity.AlertType;
import java.time.LocalDateTime;

public class AlertResponse {

    private Long id;
    private String city;
    private AlertType alertType;
    private AlertSeverity severity;
    private String message;
    private boolean active;
    private LocalDateTime createdAt;

    public AlertResponse(Long id, String city, AlertType alertType, AlertSeverity severity,
                         String message, boolean active, LocalDateTime createdAt) {
        this.id = id;
        this.city = city;
        this.alertType = alertType;
        this.severity = severity;
        this.message = message;
        this.active = active;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getCity() {
        return city;
    }

    public AlertType getAlertType() {
        return alertType;
    }

    public AlertSeverity getSeverity() {
        return severity;
    }

    public String getMessage() {
        return message;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
