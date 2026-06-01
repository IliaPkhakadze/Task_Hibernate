package org.example.dao.impl;

import org.example.config.HibernateUtil;
import org.example.dao.TrainingDao;
import org.example.entity.Training;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class TrainingDaoImpl implements TrainingDao {

    @Override
    public Training save(Training training) {
        Transaction transaction = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(training);
            transaction.commit();
            return training;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }

    @Override
    public List<Training> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Training", Training.class).list();
        }
    }
}