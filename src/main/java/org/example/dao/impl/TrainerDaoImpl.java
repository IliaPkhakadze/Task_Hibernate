package org.example.dao.impl;

import org.example.config.HibernateUtil;
import org.example.dao.TrainerDao;
import org.example.entity.Trainer;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Optional;

public class TrainerDaoImpl implements TrainerDao {

    @Override
    public Trainer save(Trainer trainer) {
        Transaction transaction = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(trainer);
            transaction.commit();
            return trainer;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }

    @Override
    public Optional<Trainer> findByUsername(String username) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Trainer trainer = session.createQuery(
                            "SELECT t FROM Trainer t JOIN FETCH t.user WHERE t.user.username = :username",
                            Trainer.class)
                    .setParameter("username", username)
                    .uniqueResult();

            return Optional.ofNullable(trainer);
        }
    }

    @Override
    public List<Trainer> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Trainer", Trainer.class).list();
        }
    }

    @Override
    public Trainer update(Trainer trainer) {
        Transaction transaction = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Trainer updatedTrainer = session.merge(trainer);
            transaction.commit();
            return updatedTrainer;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }
}