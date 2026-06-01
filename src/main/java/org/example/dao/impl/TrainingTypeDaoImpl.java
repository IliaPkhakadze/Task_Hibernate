package org.example.dao.impl;

import org.example.config.HibernateUtil;
import org.example.dao.TrainingTypeDao;
import org.example.entity.TrainingType;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Optional;

public class TrainingTypeDaoImpl implements TrainingTypeDao {

    @Override
    public TrainingType save(TrainingType trainingType) {
        Transaction transaction = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(trainingType);
            transaction.commit();
            return trainingType;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }

    @Override
    public Optional<TrainingType> findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return Optional.ofNullable(session.get(TrainingType.class, id));
        }
    }

    @Override
    public Optional<TrainingType> findByName(String name) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            TrainingType type = session.createQuery(
                            "FROM TrainingType t WHERE t.trainingTypeName = :name",
                            TrainingType.class)
                    .setParameter("name", name)
                    .uniqueResult();

            return Optional.ofNullable(type);
        }
    }

    @Override
    public List<TrainingType> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM TrainingType", TrainingType.class).list();
        }
    }
}