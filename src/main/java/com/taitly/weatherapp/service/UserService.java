package com.taitly.weatherapp.service;

import com.taitly.weatherapp.dao.UserDao;
import com.taitly.weatherapp.exception.AuthenticationException;
import com.taitly.weatherapp.exception.UserAlreadyExistsException;
import com.taitly.weatherapp.exception.UserNotFoundException;
import com.taitly.weatherapp.model.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Slf4j
public class UserService {
    private final UserDao userDao;
    private final PasswordEncoderService passwordEncoderService;

    @Autowired
    public UserService(UserDao userDao, PasswordEncoderService passwordEncoderService) {
        this.userDao = userDao;
        this.passwordEncoderService = passwordEncoderService;
    }

    @Transactional
    public User createUser(User user) {
        log.info("Trying to register user with login {}", user.getLogin());
        if (userDao.existByLogin(user.getLogin())) {
            log.warn("User with login {} already exists", user.getLogin());
            throw new UserAlreadyExistsException("User with login %s already exist".formatted(user.getLogin()));
        }
        user.setPassword(passwordEncoderService.hashPassword(user.getPassword()));
        userDao.create(user);
        log.info("User {} successfully registered", user.getLogin());
        return user;
    }

    public Optional<User> findByLogin(String login) {
        log.debug("Fetching user by login {}", login);
        return userDao.getByLogin(login);
    }

    public Optional<User> authenticate(String login, String password) {
        log.info("Authentication attempt for login {}", login);
        Optional<User> userOpt = userDao.getByLogin(login);
        if (userOpt.isEmpty()) {
            log.warn("No user found with login {}", login);
            throw new UserNotFoundException("User with login " + login + " not found");
        }

        User user = userOpt.get();
        boolean passwordMatches = passwordEncoderService.checkPassword(password, user.getPassword());

        if (!passwordMatches) {
            log.warn("Invalid password for user {}", login);
            throw new AuthenticationException("Invalid password for user " + login);
        }

        log.info("User {} authenticated successfully", login);
        return Optional.of(user);
    }
}
