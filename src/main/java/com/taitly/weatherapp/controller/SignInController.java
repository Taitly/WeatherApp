package com.taitly.weatherapp.controller;

import com.taitly.weatherapp.dto.UserDto;
import com.taitly.weatherapp.exception.AuthenticationException;
import com.taitly.weatherapp.exception.UserNotFoundException;
import com.taitly.weatherapp.model.User;
import com.taitly.weatherapp.service.CookieService;
import com.taitly.weatherapp.service.UserService;
import com.taitly.weatherapp.service.UserSessionService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.UUID;

@Controller
@RequestMapping("/sign-in")
@Slf4j
public class SignInController {
    private final UserSessionService userSessionService;
    private final CookieService cookieService;
    private final UserService userService;

    @Autowired
    public SignInController(UserSessionService userSessionService, CookieService cookieService, UserService userService) {
        this.userSessionService = userSessionService;
        this.cookieService = cookieService;
        this.userService = userService;
    }

    @GetMapping
    public String doGet(Model model) {
        log.info("Sign-in page requested");
        model.addAttribute("userDto", new UserDto());
        return "sign-in";
    }

    @PostMapping
    public String doPost(@ModelAttribute("userDto") @Valid UserDto userDto,
                         BindingResult bindingResult,
                         HttpServletResponse response,
                         Model model) {
        log.info("Login attempt for user {}", userDto.getLogin());

        if (bindingResult.hasErrors()) {
            log.warn("Validation errors: {}", bindingResult.getAllErrors());
            model.addAttribute("userDto", userDto);
            return "sign-in";
        }

        String login = userDto.getLogin();
        String password = userDto.getPassword();

        try {
            User user = userService.authenticate(login, password)
                    .orElseThrow();
            UUID uuid = userSessionService.createSession(user);
            Cookie cookie = cookieService.createCookie(uuid);
            cookieService.addCookie(response, cookie);

            log.info("User {} authenticated successfully", user.getLogin());
            return "redirect:/index";
        } catch (UserNotFoundException | AuthenticationException e) {
            log.warn("Authentication failed: {}", e.getMessage());
            bindingResult.reject("authenticationError", e.getMessage());
            return "sign-in";
        }
     }
}
