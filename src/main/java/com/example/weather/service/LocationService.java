package com.example.weather.service;

import com.example.weather.dto.LocationRequest;
import com.example.weather.dto.LocationResponse;
import com.example.weather.entity.Location;
import com.example.weather.exception.ResourceNotFoundException;
import com.example.weather.repository.LocationRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LocationService {

    private final LocationRepository locationRepository;
    private final WeatherMapper mapper;

    public LocationService(LocationRepository locationRepository, WeatherMapper mapper) {
        this.locationRepository = locationRepository;
        this.mapper = mapper;
    }

    @Transactional
    public LocationResponse saveLocation(LocationRequest request) {
        Location location = locationRepository.findByCityIgnoreCase(request.getCity())
                .orElseGet(Location::new);

        location.setCity(request.getCity().trim());
        location.setCountry(request.getCountry() == null ? "" : request.getCountry().trim());

        return mapper.toLocationResponse(locationRepository.save(location));
    }

    @Transactional(readOnly = true)
    public List<LocationResponse> getLocations() {
        return locationRepository.findAll()
                .stream()
                .map(mapper::toLocationResponse)
                .toList();
    }

    @Transactional
    public void deleteLocation(Long id) {
        if (!locationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Location not found with id " + id);
        }
        locationRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<Location> getAllLocationEntities() {
        return locationRepository.findAll();
    }
}
