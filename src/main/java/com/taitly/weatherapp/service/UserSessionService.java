package com.taitly.weatherapp.service;

import com.taitly.weatherapp.dao.UserDao;
import com.taitly.weatherapp.dao.UserSessionDao;
import com.taitly.weatherapp.exception.InvalidSessionIdFormatException;
import com.taitly.weatherapp.exception.UserNotFoundException;
import com.taitly.weatherapp.model.User;
import com.taitly.weatherapp.model.UserSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
public class UserSessionService {
    private final UserDao userDao;
    private final UserSessionDao userSessionDao;

    @Autowired
    public UserSessionService(UserDao userDao, UserSessionDao userSessionDao) {
        this.userDao = userDao;
        this.userSessionDao = userSessionDao;
    }

    @Transactional
    public UUID createSession(User user) {
        log.info("Trying to create user session with login {}", user.getLogin());
        if (!userDao.existByLogin(user.getLogin())) {
            log.warn("User with login {} not found", user.getLogin());
            throw new UserNotFoundException("User with login " + user.getLogin() + " not found");
        }
        UUID uuid = UUID.randomUUID();
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(24);

        UserSession userSession = new UserSession();
        userSession.setId(uuid);
        userSession.setUser(user);
        userSession.setExpiresAt(expiresAt);

        userSessionDao.create(userSession);
        log.info("Session for user {} successfully saved", user.getLogin());

        return uuid;
    }

    @Transactional(readOnly = true)
    public Optional<UserSession> getSessionById(String sessionId) {
        log.debug("Getting session by id: {}", sessionId);
        UUID uuid = UUID.fromString(sessionId);
        Optional<UserSession> userSessionOptional = userSessionDao.getById(uuid);
        if (userSessionOptional.isPresent()) {
            UserSession session = userSessionOptional.get();
            if (LocalDateTime.now().isAfter(session.getExpiresAt())) {
                log.info("Session {} expired. Deleting...", sessionId);
                userSessionDao.delete(uuid);
                return Optional.empty();
            }
            return userSessionOptional;
        }
        log.debug("Session {} not found", sessionId);
        return Optional.empty();
    }

    @Transactional
    public void deleteSession(String sessionId) {
        log.info("Deleting session with id: {}", sessionId);
        UUID uuid;
        try {
            uuid = UUID.fromString(sessionId);
        } catch (IllegalArgumentException | NullPointerException ex) {
            log.warn("Invalid UUID format: {}", sessionId);
            throw new InvalidSessionIdFormatException("Invalid session ID format: " + sessionId, ex);
        }
        userSessionDao.delete(uuid);
    }

    @Transactional
    @Scheduled(cron = "0 0 3 * * ?")
    public void invalidateExpiredSessions() {
        log.info("Starting scheduled task to invalidate expired sessions");
        int deletedCount = userSessionDao.deleteExpiredSession();
        log.info("Expired sessions invalidated: {}", deletedCount);
    }
}
