package com.taitly.weatherapp.dao;

import com.taitly.weatherapp.model.Location;
import com.taitly.weatherapp.model.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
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

    @Transactional
    public void deleteById(int locationId) {
        Session session = sessionFactory.getCurrentSession();
        Location location = session.find(Location.class, locationId);
        if (location != null) {
            session.remove(location);
        }
    }

    @Transactional(readOnly = true)
    public Optional<Location> getByCoordinatesAndUser(BigDecimal latitude, BigDecimal longitude, User user) {
        Session session = sessionFactory.getCurrentSession();
        return Optional.ofNullable(
                session.createQuery("SELECT l FROM Location l WHERE l.user = :user AND l.latitude = :latitude AND l.longitude = :longitude", Location.class)
                        .setParameter("latitude", latitude)
                        .setParameter("longitude", longitude)
                        .setParameter("user", user)
                        .uniqueResult()
        );
    }

    @Transactional(readOnly = true)
    public Optional<Location> getById(Integer id) {
        Session session = sessionFactory.getCurrentSession();
        return Optional.ofNullable(session.find(Location.class, id));
    }

    @Transactional(readOnly = true)
    public Long count(User user, BigDecimal latitude, BigDecimal longitude) {
        Session session = sessionFactory.getCurrentSession();
        Query<Long> query = session.createQuery("SELECT COUNT(l) FROM Location l WHERE l.user = :user AND l.latitude = :latitude AND l.longitude = :longitude", Long.class);
        query.setParameter("user", user);
        query.setParameter("latitude", latitude);
        query.setParameter("longitude", longitude);

        return query.uniqueResult();
    }
}
