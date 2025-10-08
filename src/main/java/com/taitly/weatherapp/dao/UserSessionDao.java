package com.taitly.weatherapp.dao;

import com.taitly.weatherapp.model.UserSession;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.MutationQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Repository
@Slf4j
public class UserSessionDao {
    private final SessionFactory sessionFactory;

    @Autowired
    public UserSessionDao(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Transactional
    public void create(UserSession userSession) {
        log.debug("Creating user session with ID: {}", userSession.getId());
        Session session = sessionFactory.getCurrentSession();
        session.persist(userSession);
        log.info("User session created with ID: {}", userSession.getId());
    }

    @Transactional
    public void delete(UUID sessionId) {
        log.debug("Deleting user session with ID: {}", sessionId);
        Session session = sessionFactory.getCurrentSession();
        int deletedCount = session.createMutationQuery("DELETE FROM UserSession us WHERE us.id = :id")
                .setParameter("id", sessionId)
                .executeUpdate();
        if (deletedCount == 0) {
            log.warn("Attempted to delete non-existing user session with ID: {}", sessionId);
        } else {
            log.info("User session deleted with ID: {}", sessionId);
        }
    }

    @Transactional
    public int deleteExpiredSession() {
        log.debug("Deleting expired user sessions");
        Session session = sessionFactory.getCurrentSession();
        MutationQuery query = session.createMutationQuery("DELETE FROM UserSession us WHERE us.expiresAt < NOW()");
        int deletedCount = query.executeUpdate();
        log.info("Deleted {} expired user sessions", deletedCount);
        return deletedCount;
    }

    @Transactional(readOnly = true)
    public Optional<UserSession> getById(UUID sessionId) {
        log.debug("Getting user session by ID: {}", sessionId);
        Session session = sessionFactory.getCurrentSession();
        Optional<UserSession> userSession = Optional.ofNullable(
                session.createQuery("SELECT us FROM UserSession us WHERE us.id = :id", UserSession.class)
                        .setParameter("id", sessionId)
                        .uniqueResult()
        );
        log.debug("User session found: {}", userSession.isPresent());
        return userSession;
    }
}
