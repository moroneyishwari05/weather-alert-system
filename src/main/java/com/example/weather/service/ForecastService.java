package com.example.weather.service;

import com.example.weather.client.ForecastWeatherData;
import com.example.weather.client.OpenWeatherClient;
import com.example.weather.dto.ForecastResponse;
import com.example.weather.entity.ForecastRecord;
import com.example.weather.repository.ForecastRecordRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ForecastService {

    private final OpenWeatherClient weatherClient;
    private final ForecastRecordRepository forecastRecordRepository;
    private final WeatherMapper mapper;
    private final long cacheMinutes;

    public ForecastService(
            OpenWeatherClient weatherClient,
            ForecastRecordRepository forecastRecordRepository,
            WeatherMapper mapper,
            @Value("${weather.cache.minutes}") long cacheMinutes
    ) {
        this.weatherClient = weatherClient;
        this.forecastRecordRepository = forecastRecordRepository;
        this.mapper = mapper;
        this.cacheMinutes = cacheMinutes;
    }

    @Transactional
    public List<ForecastResponse> getForecast(String city) {
        LocalDateTime freshAfter = LocalDateTime.now().minusMinutes(cacheMinutes);
        List<ForecastRecord> cached = forecastRecordRepository
                .findByCityIgnoreCaseAndFetchedAtAfterOrderByForecastTimeAsc(city, freshAfter);

        if (!cached.isEmpty()) {
            return cached.stream().map(mapper::toForecastResponse).toList();
        }

        forecastRecordRepository.deleteByCityIgnoreCase(city);

        LocalDateTime fetchedAt = LocalDateTime.now();
        List<ForecastWeatherData> externalForecast = weatherClient.fetchForecast(city);
        List<ForecastRecord> records = externalForecast.stream()
                .map(data -> toRecord(data, fetchedAt))
                .toList();

        return forecastRecordRepository.saveAll(records)
                .stream()
                .map(mapper::toForecastResponse)
                .toList();
    }

    private ForecastRecord toRecord(ForecastWeatherData data, LocalDateTime fetchedAt) {
        ForecastRecord record = new ForecastRecord();
        record.setCity(data.getCity());
        record.setCountry(data.getCountry());
        record.setForecastTime(data.getForecastTime());
        record.setTemperature(data.getTemperature());
        record.setHumidity(data.getHumidity());
        record.setWindSpeed(data.getWindSpeed());
        record.setConditionText(data.getCondition());
        record.setFetchedAt(fetchedAt);
        return record;
    }
}
