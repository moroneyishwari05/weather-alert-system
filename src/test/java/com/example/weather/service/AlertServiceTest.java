package com.example.weather.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.weather.dto.AlertResponse;
import com.example.weather.entity.WeatherRecord;
import com.example.weather.repository.WeatherAlertRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class AlertServiceTest {

    @Autowired
    private AlertService alertService;

    @Autowired
    private WeatherAlertRepository alertRepository;

    @Test
    void createsHeatAlertWhenTemperatureIsHigh() {
        WeatherRecord record = new WeatherRecord();
        record.setCity("Delhi");
        record.setCountry("IN");
        record.setTemperature(42);
        record.setHumidity(40);
        record.setWindSpeed(3);
        record.setConditionText("Clear");
        record.setRecordedAt(LocalDateTime.now());
        
        
        alertService.evaluate(record);

        List<AlertResponse> alerts = alertService.getActiveAlerts("Delhi");
        assertThat(alerts).hasSize(1);
        assertThat(alerts.get(0).getMessage()).contains("Extreme heat");
        assertThat(alertRepository.findAll()).hasSize(1);
    }
}
