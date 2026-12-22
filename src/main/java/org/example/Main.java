package org.example;

import org.example.dao.TrainingTypeDao;
import org.example.dao.impl.TrainingTypeDaoImpl;
import org.example.entity.Trainee;
import org.example.entity.Trainer;
import org.example.entity.Training;
import org.example.entity.TrainingType;
import org.example.service.TraineeService;
import org.example.service.TrainerService;
import org.example.service.TrainingService;
import org.example.service.impl.TraineeServiceImpl;
import org.example.service.impl.TrainerServiceImpl;
import org.example.service.impl.TrainingServiceImpl;

import java.time.LocalDate;

public class Main {

    public static void main(String[] args) {

        TrainingTypeDao trainingTypeDao = new TrainingTypeDaoImpl();

        TrainingType fitness = trainingTypeDao.findByName("Fitness")
                .orElseGet(() -> trainingTypeDao.save(new TrainingType("Fitness")));

        TrainingType boxing = trainingTypeDao.findByName("Boxing")
                .orElseGet(() -> trainingTypeDao.save(new TrainingType("Boxing")));

        TrainerService trainerService = new TrainerServiceImpl();
        TraineeService traineeService = new TraineeServiceImpl();
        TrainingService trainingService = new TrainingServiceImpl();

        Trainer trainer = trainerService.createTrainer(
                "Giorgi",
                "Kapanadze",
                fitness.getId()
        );

        Trainee trainee = traineeService.createTrainee(
                "Ilia",
                "Pkhakadze",
                LocalDate.of(2004, 5, 10),
                "Tbilisi"
        );

        System.out.println("Trainer username: " + trainer.getUser().getUsername());
        System.out.println("Trainer password: " + trainer.getUser().getRawPassword());

        System.out.println("Trainee username: " + trainee.getUser().getUsername());
        System.out.println("Trainee password: " + trainee.getUser().getRawPassword());

        boolean trainerLogin = trainerService.authenticate(
                trainer.getUser().getUsername(),
                trainer.getUser().getRawPassword()
        );

        boolean traineeLogin = traineeService.authenticate(
                trainee.getUser().getUsername(),
                trainee.getUser().getRawPassword()
        );

        System.out.println("Trainer login success: " + trainerLogin);
        System.out.println("Trainee login success: " + traineeLogin);

        Training training = trainingService.addTraining(
                trainee.getUser().getUsername(),
                trainer.getUser().getUsername(),
                "Morning Fitness Training",
                fitness.getId(),
                LocalDate.now(),
                60
        );

        System.out.println("Training added: " + training.getTrainingName());

        trainerService.changePassword(
                trainer.getUser().getUsername(),
                trainer.getUser().getRawPassword(),
                "newTrainerPass123"
        );

        traineeService.changePassword(
                trainee.getUser().getUsername(),
                trainee.getUser().getRawPassword(),
                "newTraineePass123"
        );

        trainerService.activateDeactivate(trainer.getUser().getUsername());
        traineeService.activateDeactivate(trainee.getUser().getUsername());

        System.out.println("Project works successfully.");
    }
}