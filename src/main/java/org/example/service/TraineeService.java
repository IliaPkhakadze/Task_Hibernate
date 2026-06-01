package org.example.service;

import org.example.entity.Trainee;
import org.example.entity.Trainer;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TraineeService {
    Trainee createTrainee(String firstName, String lastName, LocalDate dateOfBirth, String address);
    boolean authenticate(String username, String password);
    Optional<Trainee> getByUsername(String username);
    void changePassword(String username, String oldPassword, String newPassword);
    Trainee updateTrainee(String username, String firstName, String lastName, LocalDate dateOfBirth, String address);
    void activateDeactivate(String username);
    void deleteByUsername(String username);
    List<Trainer> getNotAssignedTrainers(String traineeUsername);
    void updateTrainersList(String traineeUsername, List<Trainer> trainers);
}