package com.taitly.weatherapp.service;

import com.taitly.weatherapp.dao.LocationDao;
import com.taitly.weatherapp.dto.LocationDto;
import com.taitly.weatherapp.exception.LocationNotFoundException;
import com.taitly.weatherapp.mapper.LocationMapper;
import com.taitly.weatherapp.model.Location;
import com.taitly.weatherapp.model.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.file.AccessDeniedException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
public class LocationService {
    private final LocationDao locationDao;
    private final OpenWeatherApiService apiService;
    private final LocationMapper locationMapper;

    public LocationService(LocationDao locationDao, OpenWeatherApiService apiService, LocationMapper locationMapper) {
        this.locationDao = locationDao;
        this.apiService = apiService;
        this.locationMapper = locationMapper;
    }

    public List<LocationDto> getSavedLocationsForUser(User user) {
        List<Location> locations = locationDao.getByUserId(user.getId());
        log.info("Retrieved {} saved locations for user '{}'", locations.size(), user.getLogin());
        return locations.stream()
                .map(locationMapper::toDto)
                .collect(Collectors.toList());
    }

    public List<LocationDto> searchLocationsByName(String name) {
        log.info("Searching locations by name '{}'", name);
        return apiService.getGeoLocationsByName(name);
    }

    public LocationDto addLocationForUser(LocationDto dto, User user) {
        Optional<Location> existing = locationDao.getByNameAndUser(dto.getName(), user.getId());
        if (existing.isPresent()) {
            log.info("Location '{}' already exists for user {}", dto.getName(), user.getLogin());
            return locationMapper.toDto(existing.get());
        }
        Location location = locationMapper.toEntity(dto);
        location.setUser(user);
        locationDao.create(location);
        log.info("Location '{}' saved for user '{}'", dto.getName(), user.getLogin());
        return locationMapper.toDto(location);
    }

    public void deleteLocationForUser(int locationId, User user) throws AccessDeniedException {
        Optional<Location> location = locationDao.getById(locationId);
        if (location.isEmpty()) {
            log.warn("Location with id '{}' not found", locationId);
            throw new LocationNotFoundException("Location not found");
        }
        if (!location.get().getUser().getId().equals(user.getId())) {
            log.warn("User '{}' attempted to delete location '{}' of another user", user.getLogin(), locationId);
            throw new AccessDeniedException("Cannot delete location of another user");
        }
        locationDao.deleteById(locationId);
        log.info("Location with id '{}' successfully deleted for user '{}'", locationId, user.getLogin());
    }
}
