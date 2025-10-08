package com.taitly.weatherapp.service;

import com.taitly.weatherapp.config.SpringConfigTest;
import com.taitly.weatherapp.dao.UserSessionDao;
import com.taitly.weatherapp.exception.InvalidSessionIdFormatException;
import com.taitly.weatherapp.exception.UserNotFoundException;
import com.taitly.weatherapp.model.User;
import com.taitly.weatherapp.model.UserSession;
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

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Transactional
@ActiveProfiles("test")
@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = SpringConfigTest.class)
public class UserSessionServiceTest {
    private static final String TEST_LOGIN = "test_login";
    private static final String TEST_PASSWORD = "test_password";
    private static final String NEW_LOGIN = "new_login";

    @Autowired
    private UserSessionService userSessionService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserSessionDao userSessionDao;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setLogin(TEST_LOGIN);
        testUser.setPassword(TEST_PASSWORD);
        userService.createUser(testUser);
    }

    @Nested
    @DisplayName("Create Session")
    class SessionCreationTests {
        @Test
        @DisplayName("Should create session for user")
        void shouldCreateSessionForUser() {
            UUID uuid = userSessionService.createSession(testUser);
            String sessionId = uuid.toString();
            Optional<UserSession> userSession = userSessionService.getSessionById(sessionId);

            assertTrue(userSession.isPresent());
        }

        @Test
        @DisplayName("Should throw UserNotFoundException when creating session for user with non-existent login")
        void shouldThrowUserNotFoundExceptionWhenCreatingSessionUnknownLogin() {
            User newUser = new User();
            newUser.setLogin(NEW_LOGIN);

            UserNotFoundException ex = assertThrows(UserNotFoundException.class, () -> userSessionService.createSession(newUser));
            assertTrue(ex.getMessage().contains("not found"));
        }
    }

    @Nested
    @DisplayName("Delete Session")
    class SessionDeletingTests {
        @Test
        @DisplayName("Should delete session for user")
        void shouldDeleteSessionForUser() {
            UUID uuid = userSessionService.createSession(testUser);
            String sessionId = uuid.toString();
            userSessionService.deleteSession(sessionId);
            Optional<UserSession> userSession = userSessionService.getSessionById(sessionId);

            assertTrue(userSession.isEmpty());
        }

        @Test
        @DisplayName("Should delete session for user when it expired")
        void shouldDeleteSessionWhenItExpired() {
            UserSession expiredSession = createExpiredSession(testUser);
            userSessionService.invalidateExpiredSessions();
            Optional<UserSession> deletedSession = userSessionService.getSessionById(expiredSession.getId().toString());

            assertTrue(deletedSession.isEmpty());
        }

        @Test
        @DisplayName("Should not delete any sessions when none are expired")
        void shouldNotDeleteAnySessionsWhenNoneExpired() {
            UUID uuid = userSessionService.createSession(testUser);
            userSessionService.invalidateExpiredSessions();
            Optional<UserSession> userSession = userSessionService.getSessionById(uuid.toString());

            assertTrue(userSession.isPresent());
        }

        @Test
        @DisplayName("Should not fail when deleting non-existing session")
        void shouldNotFailWhenDeletingNonExistingSession() {
            UUID randomUuid = UUID.randomUUID();
            assertDoesNotThrow(() -> userSessionService.deleteSession(randomUuid.toString()));
        }
    }

    @Nested
    @DisplayName("Delete Session - Invalid Inputs")
    class InvalidDeleteSessionTests {
        @Test
        @DisplayName("Should throw InvalidSessionIdFormatException for invalid UUID format")
        void shouldThrowInvalidSessionIdFormatExceptionForInvalidUuid() {
            String invalidUuid = "not-a-valid-uuid";
            assertThrows(InvalidSessionIdFormatException.class, () ->
                    userSessionService.deleteSession(invalidUuid)
            );
        }

        @Test
        @DisplayName("Should throw InvalidSessionIdFormatException for empty UUID string")
        void shouldThrowInvalidSessionIdFormatExceptionForEmptyUuid() {
            assertThrows(InvalidSessionIdFormatException.class, () ->
                    userSessionService.deleteSession("")
            );
        }

        @Test
        @DisplayName("Should throw InvalidSessionIdFormatException for null UUID")
        void shouldThrowInvalidSessionIdFormatExceptionForNullUuid() {
            assertThrows(InvalidSessionIdFormatException.class, () ->
                    userSessionService.deleteSession(null)
            );
        }
    }


    private UserSession createExpiredSession(User user) {
        UserSession session = new UserSession();
        session.setId(UUID.randomUUID());
        session.setUser(user);
        session.setExpiresAt(LocalDateTime.now().minusMinutes(1));
        userSessionDao.create(session);
        return session;
    }
}
