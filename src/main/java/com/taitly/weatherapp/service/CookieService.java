package com.taitly.weatherapp.service;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
public class CookieService {
    private static final String COOKIE_NAME = "uuid";
    private static final int COOKIE_MAX_AGE = 24 * 60 * 60;

    public Cookie createCookie(UUID uuid) {
        log.debug("Creating cookie for UUID {}", uuid);
        Cookie cookie = new Cookie(COOKIE_NAME, uuid.toString());
        cookie.setMaxAge(COOKIE_MAX_AGE);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        log.debug("Cookie created: name={}, value={}", cookie.getName(), cookie.getValue());
        return cookie;
    }

    public void addCookie(HttpServletResponse response, Cookie cookie) {
        log.debug("Adding cookie '{}' to response", cookie.getName());
        response.addCookie(cookie);
    }

    public void deleteCookie(HttpServletResponse response) {
        log.debug("Deleting cookie '{}'", COOKIE_NAME);
        Cookie cookie = new Cookie(COOKIE_NAME, "");
        cookie.setMaxAge(0);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        response.addCookie(cookie);
    }

    public Optional<Cookie> getCookie(HttpServletRequest request) {
        if (request.getCookies() == null) {
            log.debug("Request contains no cookies");
            return Optional.empty();
        }
        Optional<Cookie> cookieOpt = Arrays.stream(request.getCookies())
                .filter(cookie -> COOKIE_NAME.equals(cookie.getName()))
                .findFirst();

        if (cookieOpt.isPresent()) {
            log.debug("Cookie '{}' found with value '{}'", COOKIE_NAME, cookieOpt.get().getValue());
        } else {
            log.debug("Cookie '{}' not found in request", COOKIE_NAME);
        }

        return cookieOpt;
    }
}
