package org.example.service.impl;

import org.example.dao.TraineeDao;
import org.example.dao.TrainerDao;
import org.example.dao.TrainingTypeDao;
import org.example.dao.impl.TraineeDaoImpl;
import org.example.dao.impl.TrainerDaoImpl;
import org.example.dao.impl.TrainingTypeDaoImpl;
import org.example.entity.Trainer;
import org.example.entity.TrainingType;
import org.example.entity.User;
import org.example.exception.ValidationException;
import org.example.service.TrainerService;
import org.example.util.CredentialsGenerator;
import org.example.util.PasswordHasher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class TrainerServiceImpl implements TrainerService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TrainerServiceImpl.class);

    private final TrainerDao trainerDao;
    private final TraineeDao traineeDao;
    private final TrainingTypeDao trainingTypeDao;

    public TrainerServiceImpl() {
        this(new TrainerDaoImpl(), new TraineeDaoImpl(), new TrainingTypeDaoImpl());
    }

    public TrainerServiceImpl(TrainerDao trainerDao, TraineeDao traineeDao, TrainingTypeDao trainingTypeDao) {
        this.trainerDao = trainerDao;
        this.traineeDao = traineeDao;
        this.trainingTypeDao = trainingTypeDao;
    }

    @Override
    public Trainer createTrainer(String firstName, String lastName, Long specializationId) {
        validateRequired(firstName, "First name");
        validateRequired(lastName, "Last name");

        TrainingType specialization = trainingTypeDao.findById(specializationId)
                .orElseThrow(() -> new ValidationException("Training type not found"));

        // Trainees and trainers share the users table, so a username must be free in both.
        List<String> usernames = Stream.concat(
                traineeDao.findAll().stream().map(t -> t.getUser().getUsername()),
                trainerDao.findAll().stream().map(t -> t.getUser().getUsername())
        ).toList();

        String username = CredentialsGenerator.generateUsername(firstName, lastName, usernames);
        String password = CredentialsGenerator.generatePassword();

        User user = new User(firstName, lastName, username, PasswordHasher.hash(password), true);
        user.setRawPassword(password);
        Trainer trainer = new Trainer(user, specialization);

        LOGGER.info("Creating trainer profile: {}", username);
        return trainerDao.save(trainer);
    }

    @Override
    public boolean authenticate(String username, String password) {
        return trainerDao.findByUsername(username)
                .map(t -> PasswordHasher.matches(password, t.getUser().getPassword()))
                .orElse(false);
    }

    @Override
    public Optional<Trainer> getByUsername(String username) {
        return trainerDao.findByUsername(username);
    }

    @Override
    public void changePassword(String username, String oldPassword, String newPassword) {
        Trainer trainer = trainerDao.findByUsername(username)
                .orElseThrow(() -> new ValidationException("Trainer not found"));

        if (!PasswordHasher.matches(oldPassword, trainer.getUser().getPassword())) {
            throw new ValidationException("Old password is incorrect");
        }

        validateRequired(newPassword, "New password");

        trainer.getUser().setPassword(PasswordHasher.hash(newPassword));
        trainerDao.update(trainer);

        LOGGER.info("Trainer password changed: {}", username);
    }

    @Override
    public Trainer updateTrainer(String username, String firstName, String lastName, Long specializationId) {
        Trainer trainer = trainerDao.findByUsername(username)
                .orElseThrow(() -> new ValidationException("Trainer not found"));

        validateRequired(firstName, "First name");
        validateRequired(lastName, "Last name");

        TrainingType specialization = trainingTypeDao.findById(specializationId)
                .orElseThrow(() -> new ValidationException("Training type not found"));

        trainer.getUser().setFirstName(firstName);
        trainer.getUser().setLastName(lastName);
        trainer.setSpecialization(specialization);

        LOGGER.info("Updating trainer profile: {}", username);
        return trainerDao.update(trainer);
    }

    @Override
    public void activateDeactivate(String username) {
        Trainer trainer = trainerDao.findByUsername(username)
                .orElseThrow(() -> new ValidationException("Trainer not found"));

        trainer.getUser().setActive(!trainer.getUser().getActive());
        trainerDao.update(trainer);

        LOGGER.info("Trainer active status changed: {}", username);
    }

    private void validateRequired(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(fieldName + " is required");
        }
    }
}