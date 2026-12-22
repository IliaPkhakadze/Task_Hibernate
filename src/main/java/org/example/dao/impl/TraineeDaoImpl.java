package org.example.dao.impl;

import org.example.config.HibernateUtil;
import org.example.dao.TraineeDao;
import org.example.entity.Trainee;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Optional;

public class TraineeDaoImpl implements TraineeDao {

    @Override
    public Trainee save(Trainee trainee) {
        Transaction transaction = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(trainee);
            transaction.commit();
            return trainee;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }

    @Override
    public Optional<Trainee> findByUsername(String username) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Trainee trainee = session.createQuery(
                            "SELECT t FROM Trainee t JOIN FETCH t.user LEFT JOIN FETCH t.trainers WHERE t.user.username = :username",
                            Trainee.class)
                    .setParameter("username", username)
                    .uniqueResult();

            return Optional.ofNullable(trainee);
        }
    }

    @Override
    public List<Trainee> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Trainee", Trainee.class).list();
        }
    }

    @Override
    public Trainee update(Trainee trainee) {
        Transaction transaction = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Trainee updatedTrainee = session.merge(trainee);
            transaction.commit();
            return updatedTrainee;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }

    @Override
    public void delete(Trainee trainee) {
        Transaction transaction = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Trainee managedTrainee = session.merge(trainee);
            session.remove(managedTrainee);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }
}