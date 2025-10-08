package com.taitly.weatherapp.service;

import com.taitly.weatherapp.config.SpringConfigTest;
import com.taitly.weatherapp.dao.UserDao;
import com.taitly.weatherapp.exception.AuthenticationException;
import com.taitly.weatherapp.exception.UserAlreadyExistsException;
import com.taitly.weatherapp.exception.UserNotFoundException;
import com.taitly.weatherapp.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@Transactional
@ActiveProfiles("test")
@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = SpringConfigTest.class)
public class UserServiceTest {
    private static final String TEST_LOGIN = "test_login";
    private static final String TEST_PASSWORD = "test_password";
    private static final String NEW_LOGIN = "new_login";
    private static final String WRONG_PASSWORD = "wrong_password";

    @Autowired
    private UserService userService;

    @Autowired
    private UserDao userDao;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setLogin(TEST_LOGIN);
        testUser.setPassword(TEST_PASSWORD);
    }

    @Nested
    @DisplayName("User Creation")
    class UserCreationTests {
        @Test
        @DisplayName("Should save user when user is new")
        void shouldSaveUserWhenUserIsNew() {
            userService.createUser(testUser);

            assertTrue(userDao.existByLogin(TEST_LOGIN));
        }

        @Test
        @DisplayName("Should throw UserAlreadyExistsException when saving user with existing login")
        void shouldThrowUserAlreadyExistsExceptionWhenSavingExistingUser() {
            userService.createUser(testUser);

            UserAlreadyExistsException ex = assertThrows(UserAlreadyExistsException.class, () -> userService.createUser(testUser));
            assertTrue(ex.getMessage().contains("User with login"));
        }

        @Test
        @DisplayName("Should hash user password when saving new user")
        void shouldHashPasswordWhenSavingNewUser(){
            String rawPassword = testUser.getPassword();
            userService.createUser(testUser);
            User savedUser = userDao.getByLogin(testUser.getLogin()).orElseThrow();

            assertNotEquals(rawPassword, savedUser.getPassword());
        }
    }

    @Nested
    @DisplayName("Authentication")
    class AuthenticationTests {
        @Test
        @DisplayName("Should return user wrapped in Optional when authenticating with valid credentials")
        void shouldReturnUserOptionalWhenAuthenticatingWithValidCredentials() {
            String rawPassword = testUser.getPassword();
            userService.createUser(testUser);
            Optional<User> savedUser = userService.authenticate(testUser.getLogin(), rawPassword);

            assertTrue(savedUser.isPresent());
            assertEquals(testUser.getLogin(), savedUser.get().getLogin());
        }

        @Test
        @DisplayName("Should throw UserNotFoundException when authenticating with non-existent login")
        void shouldThrowUserNotFoundExceptionWhenAuthenticatingWithUnknownLogin() {
            userService.createUser(testUser);

            UserNotFoundException ex = assertThrows(UserNotFoundException.class, () -> userService.authenticate(NEW_LOGIN, testUser.getPassword()));
            assertTrue(ex.getMessage().contains("not found"));
        }

        @Test
        @DisplayName("Should throw AuthenticationException when authenticating with invalid password")
        void shouldThrowUserNotFoundExceptionWhenAuthenticatingWithInvalidPassword() {
            userService.createUser(testUser);

            AuthenticationException ex = assertThrows(AuthenticationException.class, () -> userService.authenticate(testUser.getLogin(), WRONG_PASSWORD));
            assertTrue(ex.getMessage().contains("Invalid password"));
        }
    }
}
