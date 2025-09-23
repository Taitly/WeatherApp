package com.taitly.weatherapp.controller;

import com.taitly.weatherapp.dto.LocationDto;
import com.taitly.weatherapp.dto.WeatherResponseDto;
import com.taitly.weatherapp.model.User;
import com.taitly.weatherapp.service.LocationService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.AccessDeniedException;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping(value = {"/", "/index"})
@Slf4j
public class HomePageController {
    private final LocationService locationService;

    @Autowired
    public HomePageController(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping
    public String doGet(Model model, HttpServletRequest request) {
        User user = (User) request.getAttribute("user");
        log.info("Processing GET /index request for user: {}", user.getLogin());

        List<LocationDto> savedLocationsForUserDto = locationService.getSavedLocationsForUser(user);
        log.debug("User {} has {} saved locations", user.getLogin(), savedLocationsForUserDto.size());

        List<WeatherResponseDto> weatherResponseDtos = new ArrayList<>();
        for (LocationDto location : savedLocationsForUserDto) {
            try {
                log.debug("Fetching weather data for location: id={}, name={}", location.getLocationId(), location.getName());
                WeatherResponseDto weatherResponseDto = locationService.getLocationWeatherByCoordinate(location.getLatitude(), location.getLongitude());
                weatherResponseDto.setLocationId(location.getLocationId());
                weatherResponseDto.setName(location.getName());
                weatherResponseDtos.add(weatherResponseDto);
                log.debug("Successfully fetched weather data for location id={}, name={}", location.getLocationId(), location.getName());
            } catch (Exception e) {
                log.error("Error fetching weather data for location id={}, name={}: {}", location.getLocationId(), location.getName(), e.getMessage(), e);
            }
        }

        model.addAttribute("locations", savedLocationsForUserDto);
        model.addAttribute("weatherResponseDtos", weatherResponseDtos);

        log.info("GET /index request processed successfully for user: {}", user.getLogin());
        return "index";
    }

    @DeleteMapping
    public String doDelete(@RequestParam("locationId") Integer locationId, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        User user = (User) request.getAttribute("user");
        log.info("User {} attempts to delete location with id: {}", user.getLogin(), locationId);
        try {
            locationService.deleteLocationForUser(locationId, user);
            log.info("Location with id {} successfully deleted by user {}", locationId, user.getLogin());
            redirectAttributes.addFlashAttribute("message", "Location deleted successfully");
        } catch (AccessDeniedException e) {
            log.warn("Access denied for user {} attempting to delete location with id {}", user.getLogin(), locationId);
            redirectAttributes.addFlashAttribute("error", "You do not have permission to delete this location");
            return "redirect:/index";
        } catch (Exception e) {
            log.error("Unexpected error deleting location with id {} by user {}: {}", locationId, user.getLogin(), e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "Unexpected error occurred");
            return "redirect:/index";
        }

        return "redirect:/index";
    }
}
