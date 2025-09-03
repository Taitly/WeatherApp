package com.taitly.weatherapp.dao;

import com.taitly.weatherapp.model.Location;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public class LocationDao {
    private final SessionFactory sessionFactory;

    @Autowired
    public LocationDao(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Transactional
    public void create(Location location) {
        Session session = sessionFactory.getCurrentSession();
        session.persist(location);
    }

    @Transactional(readOnly = true)
    public List<Location> getByUserId(int userId) {
        Session session = sessionFactory.getCurrentSession();
        return session.createQuery("SELECT l FROM Location l WHERE l.user.id = :userId", Location.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    @Transactional(readOnly = true)
    public Optional<Location> getByName(String name) {
        Session session = sessionFactory.getCurrentSession();
        return Optional.ofNullable(
                session.createQuery("SELECT l FROM Location l WHERE l.name = :name", Location.class)
                        .setParameter("name", name)
                        .uniqueResult()
        );
    }

    @Transactional
    public void deleteById(int locationId) {
        Session session = sessionFactory.getCurrentSession();
        Location location = session.find(Location.class, locationId);
        if (location != null) {
            session.remove(location);
        }
    }

    @Transactional(readOnly = true)
    public Optional<Location> getByNameAndUser(String name, int userId) {
        Session session = sessionFactory.getCurrentSession();
        return Optional.ofNullable(
                session.createQuery("SELECT l FROM Location l WHERE l.name = :name AND l.user.id = :userId", Location.class)
                        .setParameter("name", name)
                        .setParameter("userId", userId)
                        .uniqueResult()
        );
    }

    @Transactional(readOnly = true)
    public Optional<Location> getById(Integer id) {
        Session session = sessionFactory.getCurrentSession();
        return Optional.ofNullable(session.find(Location.class, id));
    }
}
