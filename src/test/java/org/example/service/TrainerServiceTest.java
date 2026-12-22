package org.example.service;

import org.example.entity.Trainer;
import org.example.exception.ValidationException;
import org.example.service.impl.TrainerServiceImpl;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TrainerServiceTest {

    private final InMemoryDaos daos = new InMemoryDaos();
    private final TrainerService service =
            new TrainerServiceImpl(daos.trainers, daos.trainees, daos.trainingTypes);

    @Test
    void createsTrainerWithSpecialization() {
        Trainer trainer = service.createTrainer("David", "Brown", InMemoryDaos.FITNESS_ID);

        assertEquals("David.Brown", trainer.getUser().getUsername());
        assertEquals("Fitness", trainer.getSpecialization().getTrainingTypeName());
    }

    @Test
    void rejectsUnknownSpecialization() {
        assertThrows(ValidationException.class, () -> service.createTrainer("David", "Brown", 99L));
    }

    @Test
    void switchesActiveStatus() {
        Trainer trainer = service.createTrainer("David", "Brown", InMemoryDaos.FITNESS_ID);

        service.activateDeactivate("David.Brown");

        assertFalse(trainer.getUser().getActive());
    }
}
