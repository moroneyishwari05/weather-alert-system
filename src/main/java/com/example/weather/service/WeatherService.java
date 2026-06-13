package com.example.weather.service;

import com.example.weather.client.CurrentWeatherData;
import com.example.weather.client.OpenWeatherClient;
import com.example.weather.dto.WeatherResponse;
import com.example.weather.entity.WeatherRecord;
import com.example.weather.repository.WeatherRecordRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WeatherService {

    private final OpenWeatherClient weatherClient;
    private final WeatherRecordRepository weatherRecordRepository;
    private final AlertService alertService;
    private final WeatherMapper mapper;
    private final long cacheMinutes;

    public WeatherService(
            OpenWeatherClient weatherClient,
            WeatherRecordRepository weatherRecordRepository,
            AlertService alertService,
            WeatherMapper mapper,
            @Value("${weather.cache.minutes}") long cacheMinutes
    ) {
        this.weatherClient = weatherClient;
        this.weatherRecordRepository = weatherRecordRepository;
        this.alertService = alertService;
        this.mapper = mapper;
        this.cacheMinutes = cacheMinutes;
    }

    @Transactional
    public WeatherResponse getCurrentWeather(String city) {
        return weatherRecordRepository.findTopByCityIgnoreCaseOrderByRecordedAtDesc(city)
                .filter(this::isFresh)
                .map(record -> mapper.toWeatherResponse(record, true))
                .orElseGet(() -> fetchAndSaveCurrentWeather(city));
    }

    @Transactional(readOnly = true)
    public List<WeatherResponse> getHistory(String city) {
        return weatherRecordRepository.findTop20ByCityIgnoreCaseOrderByRecordedAtDesc(city)
                .stream()
                .map(record -> mapper.toWeatherResponse(record, true))
                .toList();
    }

    @Transactional
    public WeatherResponse refreshCurrentWeather(String city) {
        return fetchAndSaveCurrentWeather(city);
    }

    private WeatherResponse fetchAndSaveCurrentWeather(String city) {
        CurrentWeatherData data = weatherClient.fetchCurrentWeather(city);

        WeatherRecord record = new WeatherRecord();
        record.setCity(data.getCity());
        record.setCountry(data.getCountry());
        record.setTemperature(data.getTemperature());
        record.setHumidity(data.getHumidity());
        record.setWindSpeed(data.getWindSpeed());
        record.setPressure(data.getPressure());
        record.setConditionText(data.getCondition());
        record.setRecordedAt(LocalDateTime.now());

        WeatherRecord saved = weatherRecordRepository.save(record);
        alertService.evaluate(saved);

        return mapper.toWeatherResponse(saved, false);
    }

    private boolean isFresh(WeatherRecord record) {
        return record.getRecordedAt().isAfter(LocalDateTime.now().minusMinutes(cacheMinutes));
    }
}
