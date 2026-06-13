package com.example.weather.service;

import com.example.weather.dto.AlertResponse;
import com.example.weather.entity.AlertSeverity;
import com.example.weather.entity.AlertType;
import com.example.weather.entity.WeatherAlert;
import com.example.weather.entity.WeatherRecord;
import com.example.weather.repository.WeatherAlertRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AlertService {

    private final WeatherAlertRepository alertRepository;
    private final WeatherMapper mapper;

    public AlertService(WeatherAlertRepository alertRepository, WeatherMapper mapper) {
        this.alertRepository = alertRepository;
        this.mapper = mapper;
    }

    @Transactional
    public void evaluate(WeatherRecord record) {
        evaluateRule(
                record,
                AlertType.HEAT,
                record.getTemperature() >= 40,
                AlertSeverity.HIGH,
                "Extreme heat warning: temperature is " + record.getTemperature() + " C"
        );

        evaluateRule(
                record,
                AlertType.WIND,
                record.getWindSpeed() >= 16.7,
                AlertSeverity.MEDIUM,
                "Strong wind warning: wind speed is " + record.getWindSpeed() + " m/s"
        );

        evaluateRule(
                record,
                AlertType.HUMIDITY,
                record.getHumidity() >= 90,
                AlertSeverity.LOW,
                "High humidity notice: humidity is " + record.getHumidity() + "%"
        );

        String condition = record.getConditionText();
        boolean stormy = StringUtils.hasText(condition)
                && condition.toLowerCase().contains("thunderstorm");
        evaluateRule(
                record,
                AlertType.STORM,
                stormy,
                AlertSeverity.HIGH,
                "Storm alert: thunderstorm conditions reported"
        );
    }

    @Transactional(readOnly = true)
    public List<AlertResponse> getActiveAlerts(String city) {
        List<WeatherAlert> alerts = StringUtils.hasText(city)
                ? alertRepository.findByCityIgnoreCaseAndActiveTrueOrderByCreatedAtDesc(city)
                : alertRepository.findByActiveTrueOrderByCreatedAtDesc();

        return alerts.stream()
                .map(mapper::toAlertResponse)
                .toList();
    }

    private void evaluateRule(WeatherRecord record, AlertType type, boolean activeNow,
                              AlertSeverity severity, String message) {
        alertRepository.findByCityIgnoreCaseAndAlertTypeAndActiveTrue(record.getCity(), type)
                .ifPresentOrElse(existing -> {
                    if (!activeNow) {
                        existing.setActive(false);
                        existing.setResolvedAt(LocalDateTime.now());
                        alertRepository.save(existing);
                    }
                }, () -> {
                    if (activeNow) {
                        WeatherAlert alert = new WeatherAlert();
                        alert.setCity(record.getCity());
                        alert.setAlertType(type);
                        alert.setSeverity(severity);
                        alert.setMessage(message);
                        alert.setActive(true);
                        alert.setCreatedAt(LocalDateTime.now());
                        alertRepository.save(alert);
                    }
                });
    }
}
