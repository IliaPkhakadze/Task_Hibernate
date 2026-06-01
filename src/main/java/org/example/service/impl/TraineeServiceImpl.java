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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

public class TraineeServiceImpl implements TraineeService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TraineeServiceImpl.class);

    private final TraineeDao traineeDao = new TraineeDaoImpl();
    private final TrainerDao trainerDao = new TrainerDaoImpl();

    @Override
    public Trainee createTrainee(String firstName, String lastName, LocalDate dateOfBirth, String address) {
        validateRequired(firstName, "First name");
        validateRequired(lastName, "Last name");

        List<String> usernames = traineeDao.findAll()
                .stream()
                .map(t -> t.getUser().getUsername())
                .toList();

        String username = CredentialsGenerator.generateUsername(firstName, lastName, usernames);
        String password = CredentialsGenerator.generatePassword();

        User user = new User(firstName, lastName, username, password, true);
        Trainee trainee = new Trainee(user, dateOfBirth, address);

        LOGGER.info("Creating trainee profile: {}", username);
        return traineeDao.save(trainee);
    }

    @Override
    public boolean authenticate(String username, String password) {
        return traineeDao.findByUsername(username)
                .map(t -> t.getUser().getPassword().equals(password))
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

        if (!trainee.getUser().getPassword().equals(oldPassword)) {
            throw new ValidationException("Old password is incorrect");
        }

        validateRequired(newPassword, "New password");

        trainee.getUser().setPassword(newPassword);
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

        return trainerDao.findAll()
                .stream()
                .filter(trainer -> !trainee.getTrainers().contains(trainer))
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