package com.taitly.weatherapp.exception;

import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

import java.nio.file.AccessDeniedException;


@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    @ExceptionHandler(UserAlreadyExistsException.class)
    public ModelAndView handleUserAlreadyExists(UserAlreadyExistsException ex, HttpServletResponse response) {
        log.warn("UserAlreadyExistsException: {}", ex.getMessage());
        response.setStatus(HttpStatus.CONFLICT.value());

        ModelAndView modelAndView = new ModelAndView("error");
        modelAndView.addObject("errorMessage", ex.getMessage());
        modelAndView.addObject("status", response.getStatus());
        return modelAndView;
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ModelAndView handleUserNotFound(UserNotFoundException ex, HttpServletResponse response) {
        log.warn("User not found: {}", ex.getMessage());
        response.setStatus(HttpStatus.NOT_FOUND.value());

        ModelAndView modelAndView = new ModelAndView("error");
        modelAndView.addObject("errorMessage", ex.getMessage());
        modelAndView.addObject("status", response.getStatus());
        return modelAndView;
    }

    @ExceptionHandler(LocationNotFoundException.class)
    public ModelAndView handleLocationNotFound(LocationNotFoundException ex, HttpServletResponse response) {
        log.warn("Location not found: {}", ex.getMessage());
        response.setStatus(HttpStatus.NOT_FOUND.value());

        ModelAndView modelAndView = new ModelAndView("error");
        modelAndView.addObject("errorMessage", ex.getMessage());
        modelAndView.addObject("status", response.getStatus());
        return modelAndView;
    }

    @ExceptionHandler(AuthenticationException.class)
    public ModelAndView handleAuthenticationException(AuthenticationException ex, HttpServletResponse response) {
        log.warn("Authentication failed: {}", ex.getMessage());
        response.setStatus(HttpStatus.UNAUTHORIZED.value());

        ModelAndView modelAndView = new ModelAndView("error");
        modelAndView.addObject("errorMessage", ex.getMessage());
        modelAndView.addObject("status", response.getStatus());
        return modelAndView;
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ModelAndView handleAccessDeniedException(AccessDeniedException ex, HttpServletResponse response) {
        log.warn("Access denied: {}", ex.getMessage());
        response.setStatus(HttpStatus.FORBIDDEN.value());

        ModelAndView modelAndView = new ModelAndView("error");
        modelAndView.addObject("errorMessage", ex.getMessage());
        modelAndView.addObject("status", response.getStatus());
        return modelAndView;
    }

    @ExceptionHandler(WeatherApiException.class)
    public ModelAndView handleWeatherApiException(WeatherApiException ex, HttpServletResponse response) {
        log.error("Weather API error: {}", ex.getMessage(), ex);
        response.setStatus(HttpStatus.BAD_GATEWAY.value());

        ModelAndView modelAndView = new ModelAndView("error");
        modelAndView.addObject("errorMessage", ex.getMessage());
        modelAndView.addObject("status", response.getStatus());
        return modelAndView;
    }

    @ExceptionHandler(WeatherApiClientException.class)
    public ModelAndView handleWeatherApiClientException(WeatherApiClientException ex, HttpServletResponse response) {
        log.error("Weather API error: {}", ex.getMessage(), ex);
        response.setStatus(HttpStatus.BAD_REQUEST.value());

        ModelAndView modelAndView = new ModelAndView("error");
        modelAndView.addObject("errorMessage", ex.getMessage());
        modelAndView.addObject("status", response.getStatus());
        return modelAndView;
    }

    @ExceptionHandler(WeatherApiServerException.class)
    public ModelAndView handleWeatherApiServerException(WeatherApiServerException ex, HttpServletResponse response) {
        log.error("Weather API error: {}", ex.getMessage(), ex);
        response.setStatus(HttpStatus.BAD_GATEWAY.value());

        ModelAndView modelAndView = new ModelAndView("error");
        modelAndView.addObject("errorMessage", ex.getMessage());
        modelAndView.addObject("status", response.getStatus());
        return modelAndView;
    }

    @ExceptionHandler(InvalidSessionIdFormatException.class)
    public ModelAndView handleInvalidSessionIdFormatException(InvalidSessionIdFormatException ex, HttpServletResponse response) {
        log.error("Invalid session ID format error: {}", ex.getMessage(), ex);
        response.setStatus(HttpStatus.BAD_REQUEST.value());

        ModelAndView modelAndView = new ModelAndView("error");
        modelAndView.addObject("errorMessage", ex.getMessage());
        modelAndView.addObject("status", response.getStatus());
        return modelAndView;
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleGeneralException(Exception ex) {
        log.error("Unexpected error occurred: ", ex);

        ModelAndView modelAndView = new ModelAndView("error");
        modelAndView.addObject("errorMessage", "Internal server error. Please try again later.");

        return modelAndView;
    }
}
