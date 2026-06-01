package org.example.config;

import org.example.entity.*;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {

    private static final SessionFactory sessionFactory = buildSessionFactory();

    private static SessionFactory buildSessionFactory() {
        try {
            Configuration configuration = new Configuration().configure("hibernate.cfg.xml");

            configuration.addAnnotatedClass(User.class);
            configuration.addAnnotatedClass(Trainee.class);
            configuration.addAnnotatedClass(Trainer.class);
            configuration.addAnnotatedClass(Training.class);
            configuration.addAnnotatedClass(TrainingType.class);

            return configuration.buildSessionFactory();
        } catch (Exception e) {
            throw new RuntimeException("SessionFactory creation failed", e);
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    public static void shutdown() {
        sessionFactory.close();
    }
}