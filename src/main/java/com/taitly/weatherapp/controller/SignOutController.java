package com.taitly.weatherapp.controller;

import com.taitly.weatherapp.service.CookieService;
import com.taitly.weatherapp.service.UserSessionService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Optional;

@Controller
@RequestMapping("/sign-out")
@Slf4j
public class SignOutController {
    private final UserSessionService userSessionService;
    private final CookieService cookieService;

    @Autowired
    public SignOutController(UserSessionService userSessionService, CookieService cookieService) {
        this.userSessionService = userSessionService;
        this.cookieService = cookieService;
    }

    @PostMapping
    public String doPost(HttpServletRequest request, HttpServletResponse response) {
        log.info("User logout requested");

        Optional<Cookie> sessionCookie = cookieService.getCookie(request);

        sessionCookie.ifPresent(cookie -> {
            userSessionService.deleteSession(cookie.getValue());
            cookieService.deleteCookie(response);
            log.info("Session {} deleted and cookie removed", cookie.getValue());
        });

        return "redirect:/sign-in";
    }
}
