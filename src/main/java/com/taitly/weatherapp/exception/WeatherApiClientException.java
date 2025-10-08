package com.taitly.weatherapp.exception;

public class WeatherApiClientException extends RuntimeException{
    public WeatherApiClientException(String message) {
        super(message);
    }
}
