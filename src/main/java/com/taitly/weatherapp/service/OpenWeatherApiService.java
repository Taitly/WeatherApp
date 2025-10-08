package com.taitly.weatherapp.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taitly.weatherapp.dto.LocationDto;
import com.taitly.weatherapp.dto.WeatherResponseDto;
import com.taitly.weatherapp.exception.WeatherApiClientException;
import com.taitly.weatherapp.exception.WeatherApiException;
import com.taitly.weatherapp.exception.WeatherApiServerException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

@Service
@Slf4j
public class OpenWeatherApiService {
    @Value("${api.key}")
    private String apiKey;
    private static final String BASE_URL = "https://api.openweathermap.org";
    private static final String GEOLOCATION_BY_NAME_PATH = "/geo/1.0/direct";
    private static final String WEATHER_BY_COORDINATES_PATH = "/data/2.5/weather";
    private static final String UNITS_OF_MEASUREMENT = "metric";
    private static final String LOCATIONS_LIMIT_NUMBER = "5";
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    @Autowired
    public OpenWeatherApiService(HttpClient httpClient, ObjectMapper objectMapper) {
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
    }

    public List<LocationDto> getGeoLocationsByName(String locationName) {
        try {
            MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
            params.add("q", locationName);
            params.add("limit", LOCATIONS_LIMIT_NUMBER);
            params.add("appid", apiKey);

            String url = buildUrl(GEOLOCATION_BY_NAME_PATH, params);
            String responseBody = sendRequest(url);

            return parseJson(responseBody, new TypeReference<List<LocationDto>>() {});
        } catch (IOException | InterruptedException e) {
            log.error("Error calling Weather API for location search: {}", locationName, e);
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            throw new WeatherApiException("Error fetching location data from Weather API", e);
        }
    }

    public WeatherResponseDto getWeatherByCoordinates(BigDecimal latitude, BigDecimal longitude) {
        try {
            MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
            params.add("lat", latitude.toString());
            params.add("lon", longitude.toString());
            params.add("appid", apiKey);
            params.add("units", UNITS_OF_MEASUREMENT);

            String url = buildUrl(WEATHER_BY_COORDINATES_PATH, params);
            String responseBody = sendRequest(url);

            return parseJson(responseBody, WeatherResponseDto.class);
        } catch (IOException | InterruptedException e) {
            log.error("Error calling Weather API for coordinates: {} : {}", latitude, longitude, e);
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            throw new WeatherApiException("Error fetching weather data from Weather API", e);
        }
    }

    private String buildUrl(String path, MultiValueMap<String, String> params) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(BASE_URL + path);
        params.forEach((key, values) -> values.forEach(value -> builder.queryParam(key, value)));
        return builder.build().toUriString();
    }

    private String sendRequest(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        int statusCode = response.statusCode();
        if (statusCode >= 400 && statusCode < 500) {
            log.error("Client error from Weather API. Status: {}, Body: {}", statusCode, response.body());
            throw new WeatherApiClientException("Client error from API with status: " + statusCode);
        } else if (statusCode >= 500 && statusCode < 600) {
            log.error("Server error from Weather API. Status: {}, Body: {}", statusCode, response.body());
            throw new WeatherApiServerException("Server error from API with status: " + statusCode);
        } else if (statusCode != 200) {
            log.error("Unexpected error from Weather API. Status: {}, Body: {}", statusCode, response.body());
            throw new WeatherApiException("API call failed with status: " + statusCode);
        }

        return response.body();
    }

    private <T> T parseJson(String json, Class<T> clazz) throws JsonProcessingException {
        return objectMapper.readValue(json, clazz);
    }

    private <T> T parseJson(String json, TypeReference<T> typeReference) throws JsonProcessingException {
        return objectMapper.readValue(json, typeReference);
    }
}
