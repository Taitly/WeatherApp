package com.taitly.weatherapp.service;

import com.taitly.weatherapp.dao.LocationDao;
import com.taitly.weatherapp.dto.LocationDto;
import com.taitly.weatherapp.dto.WeatherResponseDto;
import com.taitly.weatherapp.exception.LocationNotFoundException;
import com.taitly.weatherapp.mapper.LocationMapper;
import com.taitly.weatherapp.model.Location;
import com.taitly.weatherapp.model.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.AccessDeniedException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
public class LocationService {
    private static final int ROUND_SCALE = 7;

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

    public WeatherResponseDto getLocationWeatherByCoordinate(BigDecimal latitude, BigDecimal longitude) {
        log.info("Receiving weather info for location by coordinates:'{}', '{};", latitude, longitude);
        return apiService.getWeatherByCoordinates(latitude, longitude);
    }

    public LocationDto addLocationForUser(LocationDto locationDto, User user) {
        Optional<Location> existing = locationDao.getByCoordinatesAndUser(locationDto.getLatitude(), locationDto.getLongitude(), user);
        if (existing.isPresent()) {
            log.info("Location '{}' already exists for user {}", locationDto.getName(), user.getLogin());
            return locationMapper.toDto(existing.get());
        }
        Location location = locationMapper.toEntity(locationDto);
        location.setUser(user);
        locationDao.create(location);
        log.info("Location '{}' saved for user '{}'", locationDto.getName(), user.getLogin());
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

    public void checkIfLocationAddedByUser(List<LocationDto> locationDtos, User user) {
        Map<String, LocationDto> savedLocationMap = getSavedLocationsForUser(user).stream()
                .collect(Collectors.toMap(
                        loc -> roundCoordinate(loc.getLatitude()).toString() + "," + roundCoordinate(loc.getLongitude()).toString(),
                        loc -> loc
                ));
        for (LocationDto locationDto : locationDtos) {
            String key = roundCoordinate(locationDto.getLatitude()).toString() + "," + roundCoordinate(locationDto.getLongitude()).toString();
            LocationDto savedLocation = savedLocationMap.get(key);
            if (savedLocation != null) {
                locationDto.setLocationId(savedLocation.getLocationId());
            }

            Long count = locationDao.count(user, roundCoordinate(locationDto.getLatitude()),
                    roundCoordinate(locationDto.getLongitude()));
            if (count != null && count == 1) {
                locationDto.setAddedToDatabase(true);
            }
        }
    }

    private static BigDecimal roundCoordinate(BigDecimal value) {
        if (value == null) return null;
        return value.setScale(ROUND_SCALE, RoundingMode.HALF_UP);
    }
}
