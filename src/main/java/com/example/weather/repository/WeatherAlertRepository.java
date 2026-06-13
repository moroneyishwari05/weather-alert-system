package com.example.weather.repository;

import com.example.weather.entity.AlertType;
import com.example.weather.entity.WeatherAlert;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WeatherAlertRepository extends JpaRepository<WeatherAlert, Long> {

    List<WeatherAlert> findByActiveTrueOrderByCreatedAtDesc();

    List<WeatherAlert> findByCityIgnoreCaseAndActiveTrueOrderByCreatedAtDesc(String city);

    Optional<WeatherAlert> findByCityIgnoreCaseAndAlertTypeAndActiveTrue(String city, AlertType alertType);
}
