package com.example.weather.repository;

import com.example.weather.entity.Location;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LocationRepository extends JpaRepository<Location, Long> {

    Optional<Location> findByCityIgnoreCase(String city);
}
