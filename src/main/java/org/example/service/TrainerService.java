package org.example.service;

import org.example.entity.Trainer;

import java.util.Optional;

public interface TrainerService {
    Trainer createTrainer(String firstName, String lastName, Long specializationId);
    boolean authenticate(String username, String password);
    Optional<Trainer> getByUsername(String username);
    void changePassword(String username, String oldPassword, String newPassword);
    Trainer updateTrainer(String username, String firstName, String lastName, Long specializationId);
    void activateDeactivate(String username);
}