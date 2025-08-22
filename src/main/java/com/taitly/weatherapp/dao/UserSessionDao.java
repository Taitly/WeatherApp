package com.taitly.weatherapp.dao;

import com.taitly.weatherapp.model.UserSession;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.MutationQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public class UserSessionDao {
    private final SessionFactory sessionFactory;

    @Autowired
    public UserSessionDao(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Transactional
    public void create(UserSession userSession) {
        Session session = sessionFactory.getCurrentSession();
        session.persist(userSession);
    }

    @Transactional
    public void delete(String uuid) {
        Session session = sessionFactory.getCurrentSession();
        UserSession userSession = session.find(UserSession.class, uuid);
        if (userSession != null) {
            session.remove(userSession);
        }
    }

    @Transactional
    public void deleteExpiredSession() {
        Session session = sessionFactory.getCurrentSession();
        MutationQuery query = session.createMutationQuery("DELETE FROM UserSession us WHERE us.expiresAt < NOW()");
        query.executeUpdate();
    }

    @Transactional(readOnly = true)
    public Optional<UserSession> getById(String uuid) {
        Session session = sessionFactory.getCurrentSession();
        return Optional.ofNullable(
          session.createQuery("SELECT us FROM UserSession us WHERE us.id = :id", UserSession.class)
                  .setParameter("id", uuid)
                  .uniqueResult()
        );
    }
}
