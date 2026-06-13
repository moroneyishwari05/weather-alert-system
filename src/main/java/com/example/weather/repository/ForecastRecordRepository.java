package com.example.weather.repository;

import com.example.weather.entity.ForecastRecord;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ForecastRecordRepository extends JpaRepository<ForecastRecord, Long> {

    List<ForecastRecord> findByCityIgnoreCaseAndFetchedAtAfterOrderByForecastTimeAsc(
            String city,
            LocalDateTime fetchedAfter
    );

    void deleteByCityIgnoreCase(String city);
}
