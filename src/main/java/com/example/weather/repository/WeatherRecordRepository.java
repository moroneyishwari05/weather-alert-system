package com.example.weather.repository;

import com.example.weather.entity.WeatherRecord;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WeatherRecordRepository extends JpaRepository<WeatherRecord, Long> {

    Optional<WeatherRecord> findTopByCityIgnoreCaseOrderByRecordedAtDesc(String city);

    List<WeatherRecord> findTop20ByCityIgnoreCaseOrderByRecordedAtDesc(String city);
}
