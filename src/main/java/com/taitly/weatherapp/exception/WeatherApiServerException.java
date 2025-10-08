package com.taitly.weatherapp.exception;

public class WeatherApiServerException extends RuntimeException{
    public WeatherApiServerException(String message) {
        super(message);
    }
}
