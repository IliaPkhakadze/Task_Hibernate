package org.example.service;

import org.example.entity.Training;

import java.time.LocalDate;
import java.util.List;

public interface TrainingService {
    Training addTraining(String traineeUsername, String trainerUsername, String trainingName,
                         Long trainingTypeId, LocalDate trainingDate, Integer duration);

    List<Training> getTraineeTrainings(String traineeUsername, LocalDate fromDate, LocalDate toDate,
                                       String trainerName, String trainingTypeName);

    List<Training> getTrainerTrainings(String trainerUsername, LocalDate fromDate, LocalDate toDate,
                                       String traineeName);
}