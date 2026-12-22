package org.example.service.impl;

import org.example.dao.TraineeDao;
import org.example.dao.TrainerDao;
import org.example.dao.TrainingDao;
import org.example.dao.TrainingTypeDao;
import org.example.dao.impl.TraineeDaoImpl;
import org.example.dao.impl.TrainerDaoImpl;
import org.example.dao.impl.TrainingDaoImpl;
import org.example.dao.impl.TrainingTypeDaoImpl;
import org.example.entity.Trainee;
import org.example.entity.Trainer;
import org.example.entity.Training;
import org.example.entity.TrainingType;
import org.example.exception.ValidationException;
import org.example.service.TrainingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.List;

public class TrainingServiceImpl implements TrainingService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TrainingServiceImpl.class);

    private final TraineeDao traineeDao;
    private final TrainerDao trainerDao;
    private final TrainingDao trainingDao;
    private final TrainingTypeDao trainingTypeDao;

    public TrainingServiceImpl() {
        this(new TraineeDaoImpl(), new TrainerDaoImpl(), new TrainingDaoImpl(), new TrainingTypeDaoImpl());
    }

    public TrainingServiceImpl(TraineeDao traineeDao, TrainerDao trainerDao,
                               TrainingDao trainingDao, TrainingTypeDao trainingTypeDao) {
        this.traineeDao = traineeDao;
        this.trainerDao = trainerDao;
        this.trainingDao = trainingDao;
        this.trainingTypeDao = trainingTypeDao;
    }

    @Override
    public Training addTraining(String traineeUsername, String trainerUsername, String trainingName,
                                Long trainingTypeId, LocalDate trainingDate, Integer duration) {

        validateRequired(trainingName, "Training name");

        if (trainingDate == null) {
            throw new ValidationException("Training date is required");
        }

        if (duration == null || duration <= 0) {
            throw new ValidationException("Training duration must be positive");
        }

        Trainee trainee = traineeDao.findByUsername(traineeUsername)
                .orElseThrow(() -> new ValidationException("Trainee not found"));

        Trainer trainer = trainerDao.findByUsername(trainerUsername)
                .orElseThrow(() -> new ValidationException("Trainer not found"));

        TrainingType trainingType = trainingTypeDao.findById(trainingTypeId)
                .orElseThrow(() -> new ValidationException("Training type not found"));

        Training training = new Training(
                trainee,
                trainer,
                trainingName,
                trainingType,
                trainingDate,
                duration
        );

        LOGGER.info("Adding training: {}", trainingName);
        return trainingDao.save(training);
    }

    @Override
    public List<Training> getTraineeTrainings(String traineeUsername, LocalDate fromDate, LocalDate toDate,
                                              String trainerName, String trainingTypeName) {
        return trainingDao.findAll()
                .stream()
                .filter(t -> t.getTrainee().getUser().getUsername().equals(traineeUsername))
                .filter(t -> fromDate == null || !t.getTrainingDate().isBefore(fromDate))
                .filter(t -> toDate == null || !t.getTrainingDate().isAfter(toDate))
                .filter(t -> trainerName == null || t.getTrainer().getUser().getFirstName().equalsIgnoreCase(trainerName))
                .filter(t -> trainingTypeName == null || t.getTrainingType().getTrainingTypeName().equalsIgnoreCase(trainingTypeName))
                .toList();
    }

    @Override
    public List<Training> getTrainerTrainings(String trainerUsername, LocalDate fromDate, LocalDate toDate,
                                              String traineeName) {
        return trainingDao.findAll()
                .stream()
                .filter(t -> t.getTrainer().getUser().getUsername().equals(trainerUsername))
                .filter(t -> fromDate == null || !t.getTrainingDate().isBefore(fromDate))
                .filter(t -> toDate == null || !t.getTrainingDate().isAfter(toDate))
                .filter(t -> traineeName == null || t.getTrainee().getUser().getFirstName().equalsIgnoreCase(traineeName))
                .toList();
    }

    private void validateRequired(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(fieldName + " is required");
        }
    }
}