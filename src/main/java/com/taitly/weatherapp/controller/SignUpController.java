package com.taitly.weatherapp.controller;

import com.taitly.weatherapp.dto.UserRegistrationDto;
import com.taitly.weatherapp.exception.UserAlreadyExistsException;
import com.taitly.weatherapp.mapper.UserMapper;
import com.taitly.weatherapp.model.User;
import com.taitly.weatherapp.service.UserService;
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

@Controller
@RequestMapping("/sign-up")
@Slf4j
public class SignUpController {
    private final UserService userService;
    private final UserMapper userMapper;

    @Autowired
    public SignUpController(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }

    @GetMapping
    public String doGet(Model model) {
        log.info("GET /sign-up - Show registration form");
        model.addAttribute("userRegistrationDto", new UserRegistrationDto());
        return "sign-up";
    }

    @PostMapping
    public String doPost(@ModelAttribute("userRegistrationDto") @Valid UserRegistrationDto userRegistrationDto,
                         BindingResult bindingResult,
                         Model model) {
        log.info("POST /sign-up - Registration attempt for login: {}", userRegistrationDto.getLogin());

        if (bindingResult.hasErrors()) {
            log.warn("Validation errors during registration for login: {}", userRegistrationDto.getLogin());
            model.addAttribute("userRegistrationDto", userRegistrationDto);
            return "sign-up";
        }

        try {
            User userToSave = userMapper.toEntity(userRegistrationDto);
            userService.createUser(userToSave);
            log.info("User successfully registered with login: {}", userRegistrationDto.getLogin());
            return "redirect:/sign-in";
        } catch (UserAlreadyExistsException ex) {
            log.warn("Registration failed - user already exists: {}", userRegistrationDto.getLogin());
            bindingResult.rejectValue("login", "error.user", ex.getMessage());
            model.addAttribute("userRegistrationDto", userRegistrationDto);
            return "sign-up";
        }
    }
}
