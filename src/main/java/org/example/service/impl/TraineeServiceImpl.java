package org.example.service.impl;

import org.example.dao.TraineeDao;
import org.example.dao.TrainerDao;
import org.example.dao.impl.TraineeDaoImpl;
import org.example.dao.impl.TrainerDaoImpl;
import org.example.entity.Trainee;
import org.example.entity.Trainer;
import org.example.entity.User;
import org.example.exception.ValidationException;
import org.example.service.TraineeService;
import org.example.util.CredentialsGenerator;
import org.example.util.PasswordHasher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class TraineeServiceImpl implements TraineeService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TraineeServiceImpl.class);

    private final TraineeDao traineeDao;
    private final TrainerDao trainerDao;

    public TraineeServiceImpl() {
        this(new TraineeDaoImpl(), new TrainerDaoImpl());
    }

    public TraineeServiceImpl(TraineeDao traineeDao, TrainerDao trainerDao) {
        this.traineeDao = traineeDao;
        this.trainerDao = trainerDao;
    }

    @Override
    public Trainee createTrainee(String firstName, String lastName, LocalDate dateOfBirth, String address) {
        validateRequired(firstName, "First name");
        validateRequired(lastName, "Last name");

        // Trainees and trainers share the users table, so a username must be free in both.
        List<String> usernames = Stream.concat(
                traineeDao.findAll().stream().map(t -> t.getUser().getUsername()),
                trainerDao.findAll().stream().map(t -> t.getUser().getUsername())
        ).toList();

        String username = CredentialsGenerator.generateUsername(firstName, lastName, usernames);
        String password = CredentialsGenerator.generatePassword();

        User user = new User(firstName, lastName, username, PasswordHasher.hash(password), true);
        user.setRawPassword(password);
        Trainee trainee = new Trainee(user, dateOfBirth, address);

        LOGGER.info("Creating trainee profile: {}", username);
        return traineeDao.save(trainee);
    }

    @Override
    public boolean authenticate(String username, String password) {
        return traineeDao.findByUsername(username)
                .map(t -> PasswordHasher.matches(password, t.getUser().getPassword()))
                .orElse(false);
    }

    @Override
    public Optional<Trainee> getByUsername(String username) {
        return traineeDao.findByUsername(username);
    }

    @Override
    public void changePassword(String username, String oldPassword, String newPassword) {
        Trainee trainee = traineeDao.findByUsername(username)
                .orElseThrow(() -> new ValidationException("Trainee not found"));

        if (!PasswordHasher.matches(oldPassword, trainee.getUser().getPassword())) {
            throw new ValidationException("Old password is incorrect");
        }

        validateRequired(newPassword, "New password");

        trainee.getUser().setPassword(PasswordHasher.hash(newPassword));
        traineeDao.update(trainee);

        LOGGER.info("Trainee password changed: {}", username);
    }

    @Override
    public Trainee updateTrainee(String username, String firstName, String lastName,
                                 LocalDate dateOfBirth, String address) {
        Trainee trainee = traineeDao.findByUsername(username)
                .orElseThrow(() -> new ValidationException("Trainee not found"));

        validateRequired(firstName, "First name");
        validateRequired(lastName, "Last name");

        trainee.getUser().setFirstName(firstName);
        trainee.getUser().setLastName(lastName);
        trainee.setDateOfBirth(dateOfBirth);
        trainee.setAddress(address);

        LOGGER.info("Updating trainee profile: {}", username);
        return traineeDao.update(trainee);
    }

    @Override
    public void activateDeactivate(String username) {
        Trainee trainee = traineeDao.findByUsername(username)
                .orElseThrow(() -> new ValidationException("Trainee not found"));

        trainee.getUser().setActive(!trainee.getUser().getActive());
        traineeDao.update(trainee);

        LOGGER.info("Trainee active status changed: {}", username);
    }

    @Override
    public void deleteByUsername(String username) {
        Trainee trainee = traineeDao.findByUsername(username)
                .orElseThrow(() -> new ValidationException("Trainee not found"));

        LOGGER.info("Deleting trainee profile: {}", username);
        traineeDao.delete(trainee);
    }

    @Override
    public List<Trainer> getNotAssignedTrainers(String traineeUsername) {
        Trainee trainee = traineeDao.findByUsername(traineeUsername)
                .orElseThrow(() -> new ValidationException("Trainee not found"));

        // Compared by id, because each query returns new Trainer objects.
        Set<Long> assignedIds = trainee.getTrainers()
                .stream()
                .map(Trainer::getId)
                .collect(Collectors.toSet());

        return trainerDao.findAll()
                .stream()
                .filter(trainer -> !assignedIds.contains(trainer.getId()))
                .toList();
    }

    @Override
    public void updateTrainersList(String traineeUsername, List<Trainer> trainers) {
        Trainee trainee = traineeDao.findByUsername(traineeUsername)
                .orElseThrow(() -> new ValidationException("Trainee not found"));

        trainee.getTrainers().clear();
        trainee.getTrainers().addAll(new HashSet<>(trainers));

        traineeDao.update(trainee);
        LOGGER.info("Trainee trainers list updated: {}", traineeUsername);
    }

    private void validateRequired(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(fieldName + " is required");
        }
    }
}