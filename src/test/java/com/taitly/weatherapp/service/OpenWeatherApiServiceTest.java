package com.taitly.weatherapp.service;

import com.taitly.weatherapp.config.SpringConfigTest;
import com.taitly.weatherapp.dto.LocationDto;
import com.taitly.weatherapp.dto.WeatherResponseDto;
import com.taitly.weatherapp.exception.WeatherApiClientException;
import com.taitly.weatherapp.exception.WeatherApiServerException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;


import java.io.IOException;
import java.math.BigDecimal;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@ExtendWith(MockitoExtension.class)
@SpringJUnitConfig(SpringConfigTest.class)
public class OpenWeatherApiServiceTest {
    private static final double DELTA = 0.001;
    private static final BigDecimal BIG_DECIMAL_DELTA = new BigDecimal("0.0001");

    @Autowired
    private OpenWeatherApiService openWeatherApiService;

    @MockitoBean
    private HttpClient httpClient;

    @Test
    @DisplayName("Returns list with expected location for given city name")
    void shouldReturnExpectedLocationByName() throws IOException, InterruptedException {
        String jsonResponse = """
                [
                 {
                  "name": "Minsk",
                  "lat": 53.9024716,
                  "lon": 27.5618225,
                  "country": "BY"
                 }
                ]
                """;
        String locationName = "Minsk";

        stubHttpResponse(200, jsonResponse);

        List<LocationDto> locations = openWeatherApiService.getGeoLocationsByName(locationName);
        LocationDto location = locations.get(0);

        assertAll(
                () -> assertEquals("Minsk", location.getName()),
                () -> assertEquals("53.9024716", location.getLatitude().toString()),
                () -> assertEquals("27.5618225", location.getLongitude().toString()),
                () -> assertEquals("BY", location.getCountry())
        );

        verifyHttpRequestSentOnce();
    }

    @Test
    @DisplayName("Returns detail weather information for location by it's coordinates")
    void shouldReturnWeatherInformationForLocationByCoordinates() throws IOException, InterruptedException {
        String jsonResponse = """
                 {
                   "coord": {
                     "lon": 27.5618,
                     "lat": 53.9025
                   },
                   "weather": [
                     {
                       "main": "Clouds",
                       "description": "overcast clouds",
                       "icon": "04d"
                     }
                   ],
                   "main": {
                     "temp": 286.79,
                     "feels_like": 285.88,
                     "pressure": 1022,
                     "humidity": 64
                   },
                   "wind": {
                     "speed": 0.86
                   },
                   "clouds": {
                     "all": 94
                   },
                   "sys": {
                     "country": "BY"
                   },
                   "name": "Minsk City"
                 }
                """;

        BigDecimal longitude = new BigDecimal("27.5618");
        BigDecimal latitude = new BigDecimal("53.9025");

        stubHttpResponse(200, jsonResponse);

        WeatherResponseDto weatherResponseDto = openWeatherApiService.getWeatherByCoordinates(latitude, longitude);
        BigDecimal actualLongitude = weatherResponseDto.getCoordination().getLongitude();
        BigDecimal actualLatitude = weatherResponseDto.getCoordination().getLatitude();

        assertAll(
                () -> assertEquals("Minsk City", weatherResponseDto.getName()),
                () -> assertTrue(longitude.subtract(actualLongitude).abs().compareTo(BIG_DECIMAL_DELTA) <= 0),
                () -> assertTrue(latitude.subtract(actualLatitude).abs().compareTo(BIG_DECIMAL_DELTA) <= 0),
                () -> assertEquals("Clouds", weatherResponseDto.getWeather().get(0).getMain()),
                () -> assertEquals("overcast clouds", weatherResponseDto.getWeather().get(0).getDescription()),
                () -> assertEquals("04d", weatherResponseDto.getWeather().get(0).getIcon()),
                () -> assertEquals(286.79, weatherResponseDto.getWeatherInfo().getTemp(), DELTA),
                () -> assertEquals(285.88, weatherResponseDto.getWeatherInfo().getFeels_like(), DELTA),
                () -> assertEquals(1022, weatherResponseDto.getWeatherInfo().getPressure(), DELTA),
                () -> assertEquals(64, weatherResponseDto.getWeatherInfo().getHumidity(), DELTA),
                () -> assertEquals(0.86, weatherResponseDto.getWind().getSpeed(), DELTA),
                () -> assertEquals(94, weatherResponseDto.getClouds().getAll(), DELTA),
                () -> assertEquals("BY", weatherResponseDto.getSys().getCountry())
        );

        verifyHttpRequestSentOnce();
    }

    @Test
    @DisplayName("Throws exception when API returns 4xx client error")
    void shouldThrowExceptionWhenClientErrorResponse() throws IOException, InterruptedException {
        String jsonResponse = "[]";
        String locationName = "Minsk";

        stubHttpResponse(400, jsonResponse);

        WeatherApiClientException ex = assertThrows(WeatherApiClientException.class, () -> openWeatherApiService.getGeoLocationsByName(locationName));
        assertTrue(ex.getMessage().contains("Client error"));
        assertTrue(ex.getMessage().contains("400"));

        verifyHttpRequestSentOnce();
    }

    @Test
    @DisplayName("Throws exception when API returns 5xx server error")
    void shouldThrowExceptionWhenServerErrorResponse() throws IOException, InterruptedException {
        String jsonResponse = "[]";
        BigDecimal latitude = BigDecimal.valueOf(53.9024716);
        BigDecimal longitude = BigDecimal.valueOf(27.5618225);

        stubHttpResponse(500, jsonResponse);

        WeatherApiServerException ex = assertThrows(WeatherApiServerException.class, () -> openWeatherApiService.getWeatherByCoordinates(latitude, longitude));
        assertTrue(ex.getMessage().contains("Server error"));
        assertTrue(ex.getMessage().contains("500"));

        verifyHttpRequestSentOnce();
    }

    private void stubHttpResponse(int statusCode, String body) throws IOException, InterruptedException {
        HttpResponse<String> mockHttpResponse = Mockito.mock(HttpResponse.class);
        Mockito.when(mockHttpResponse.statusCode()).thenReturn(statusCode);
        Mockito.when(mockHttpResponse.body()).thenReturn(body);

        Mockito.when(httpClient.send(Mockito.any(HttpRequest.class), Mockito.any(HttpResponse.BodyHandler.class)))
                .thenReturn(mockHttpResponse);
    }

    private void verifyHttpRequestSentOnce() throws IOException, InterruptedException {
        Mockito.verify(httpClient, Mockito.times(1))
                .send(Mockito.any(HttpRequest.class), Mockito.any(HttpResponse.BodyHandler.class));
    }
}
