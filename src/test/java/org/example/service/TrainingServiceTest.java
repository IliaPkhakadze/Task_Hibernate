package org.example.service;

import org.example.exception.ValidationException;
import org.example.service.impl.TraineeServiceImpl;
import org.example.service.impl.TrainerServiceImpl;
import org.example.service.impl.TrainingServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TrainingServiceTest {

    private static final LocalDate DATE = LocalDate.of(2026, 6, 10);

    private final InMemoryDaos daos = new InMemoryDaos();
    private final TrainingService service =
            new TrainingServiceImpl(daos.trainees, daos.trainers, daos.trainings, daos.trainingTypes);

    @BeforeEach
    void setUp() {
        new TraineeServiceImpl(daos.trainees, daos.trainers).createTrainee("John", "Smith", null, null);
        new TrainerServiceImpl(daos.trainers, daos.trainees, daos.trainingTypes)
                .createTrainer("David", "Brown", InMemoryDaos.FITNESS_ID);
    }

    @Test
    void filtersTraineeTrainingsByDate() {
        add("John.Smith", 60);

        assertEquals(1, service.getTraineeTrainings("John.Smith", DATE, DATE, "David", "Fitness").size());
        assertEquals(0, service.getTraineeTrainings("John.Smith", DATE.plusDays(1), null, null, null).size());
    }

    @Test
    void rejectsNonPositiveDuration() {
        assertThrows(ValidationException.class, () -> add("John.Smith", 0));
    }

    @Test
    void rejectsUnknownTrainee() {
        assertThrows(ValidationException.class, () -> add("Nobody", 60));
    }

    private void add(String traineeUsername, int duration) {
        service.addTraining(traineeUsername, "David.Brown", "Leg Day", InMemoryDaos.FITNESS_ID, DATE, duration);
    }
}
