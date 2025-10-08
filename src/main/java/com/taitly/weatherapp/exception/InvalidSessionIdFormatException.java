package com.taitly.weatherapp.exception;

public class InvalidSessionIdFormatException extends RuntimeException {
    public InvalidSessionIdFormatException(String message, Throwable cause) {
        super(message, cause);
    }
}
