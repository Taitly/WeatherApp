package com.taitly.weatherapp.dao;

import com.taitly.weatherapp.model.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public class UserDao {
    private final SessionFactory sessionFactory;

    @Autowired
    public UserDao(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Transactional
    public void create(User user) {
        Session session = sessionFactory.getCurrentSession();
        session.persist(user);
    }

    @Transactional(readOnly = true)
    public Optional<User> getByLogin(String login) {
        Session session = sessionFactory.getCurrentSession();
        return Optional.ofNullable(
                session.createQuery("SELECT u FROM User u WHERE u.login = :login", User.class)
                        .setParameter("login", login)
                        .uniqueResult()
        );
    }

    @Transactional(readOnly = true)
    public boolean existByLogin(String login) {
        Session session = sessionFactory.getCurrentSession();
        Long count = session.createQuery("SELECT COUNT(u) FROM User u WHERE u.login = :login", Long.class)
                .setParameter("login", login)
                .uniqueResult();
        return count != null && count > 0;
    }
}
