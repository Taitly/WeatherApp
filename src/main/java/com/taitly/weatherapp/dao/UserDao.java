package com.taitly.weatherapp.dao;

import com.taitly.weatherapp.model.User;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@Slf4j
public class UserDao {
    private final SessionFactory sessionFactory;

    @Autowired
    public UserDao(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Transactional
    public void create(User user) {
        log.debug("Create user with login: {}", user.getLogin());
        Session session = sessionFactory.getCurrentSession();
        session.persist(user);
        log.info("User created with login: {}", user.getLogin());
    }

    @Transactional(readOnly = true)
    public Optional<User> getByLogin(String login) {
        log.debug("Get user by login: {}", login);
        Session session = sessionFactory.getCurrentSession();
        Optional<User> user = Optional.ofNullable(
                session.createQuery("SELECT u FROM User u WHERE u.login = :login", User.class)
                        .setParameter("login", login)
                        .uniqueResult()
        );
        log.debug("User found: {}", user.isPresent());
        return user;
    }

    @Transactional(readOnly = true)
    public boolean existByLogin(String login) {
        log.debug("Check exist user by login: {}", login);
        Session session = sessionFactory.getCurrentSession();
        Long count = session.createQuery("SELECT COUNT(u) FROM User u WHERE u.login = :login", Long.class)
                .setParameter("login", login)
                .uniqueResult();
        boolean exists = count != null && count > 0;
        log.debug("User exists: {}", exists);
        return exists;
    }
}
