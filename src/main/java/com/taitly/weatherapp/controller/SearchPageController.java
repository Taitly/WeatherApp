package com.taitly.weatherapp.controller;

import com.taitly.weatherapp.dto.LocationDto;
import com.taitly.weatherapp.model.User;
import com.taitly.weatherapp.service.LocationService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.AccessDeniedException;
import java.util.List;

@Controller
@RequestMapping("/search")
@Slf4j
public class SearchPageController {
    private final LocationService locationService;

    @Autowired
    public SearchPageController(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping
    public String doGet(Model model, HttpServletRequest request) {
        String query = (String) request.getAttribute("queryAttribute");
        User user = (User) request.getAttribute("user");
        log.info("Received search request with query='{}' from user={}", query, user.getLogin());

        List<LocationDto> locationDtos = locationService.searchLocationsByName(query);
        log.debug("Search query='{}' returned {} locations", query, locationDtos.size());

        locationService.checkIfLocationAddedByUser(locationDtos, user);

        model.addAttribute("login", user.getLogin());
        model.addAttribute("query", query);
        model.addAttribute("locationDtos", locationDtos);

        log.debug("Search query='{}' returned {} locations", query, locationDtos.size());
        return "search-results";
    }

    @PostMapping
    public String doPost(HttpServletRequest request,
                         @ModelAttribute("locationDto") LocationDto locationDto,
                         RedirectAttributes redirectAttributes) {
        String query = (String) request.getAttribute("queryAttribute");
        User user = (User) request.getAttribute("user");
        log.info("User {} attempts to add location: {}", user.getLogin(), locationDto);

        try {
            locationService.addLocationForUser(locationDto, user);
            log.info("Location added successfully for user {}", user.getLogin());
        } catch (Exception e) {
            log.error("Error adding location for user {}: {}", user.getLogin(), e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "Failed to add location");
            return "redirect:/search";
        }

        redirectAttributes.addAttribute("query", query);
        return "redirect:/search";
    }

    @DeleteMapping
    public String doDelete(@RequestParam("locationId") Integer locationId, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        String query = (String) request.getAttribute("queryAttribute");
        User user = (User) request.getAttribute("user");
        log.info("User {} attempts to delete location with id {}", user.getLogin(), locationId);

        try {
            locationService.deleteLocationForUser(locationId, user);
            log.info("Location with id {} deleted successfully by user {}", locationId,user.getLogin());
            redirectAttributes.addAttribute("query", query);
            redirectAttributes.addAttribute("query", query);
            redirectAttributes.addFlashAttribute("message", "Location removed successfully");
        } catch (AccessDeniedException e) {
            log.warn("Access denied: user {} tried to delete location id {} of another user", user.getLogin(), locationId);
            redirectAttributes.addFlashAttribute("error", "You do not have permission to remove this location");
            return "redirect:/search";
        } catch (Exception e) {
            log.error("Unexpected error deleting location id {} by user {}: {}", locationId, user.getLogin(), e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "Unexpected error occurred");
            return "redirect:/search";
        }

        return "redirect:/search";
    }
}
