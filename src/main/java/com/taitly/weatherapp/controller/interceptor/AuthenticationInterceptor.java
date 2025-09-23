package com.taitly.weatherapp.controller.interceptor;

import com.taitly.weatherapp.model.User;
import com.taitly.weatherapp.model.UserSession;
import com.taitly.weatherapp.service.CookieService;
import com.taitly.weatherapp.service.UserSessionService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Optional;

public class AuthenticationInterceptor implements HandlerInterceptor {
    private final CookieService cookieService;
    private final UserSessionService userSessionService;

    @Autowired
    public AuthenticationInterceptor(CookieService cookieService, UserSessionService userSessionService) {
        this.cookieService = cookieService;
        this.userSessionService = userSessionService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {
        Optional<Cookie> cookieOpt = cookieService.getCookie(request);

        if (cookieOpt.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/sign-in");
            return false;
        }

        String sessionId = cookieOpt.get().getValue();
        Optional<UserSession> sessionOpt = userSessionService.getSessionById(sessionId);

        if (sessionOpt.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/sign-in");
            return false;
        }

        User user = sessionOpt.get().getUser();
        request.setAttribute("user", user);

        return true;
    }
}
