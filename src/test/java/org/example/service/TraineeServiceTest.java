package org.example.service;

import org.example.entity.Trainee;
import org.example.entity.User;
import org.example.exception.ValidationException;
import org.example.service.impl.TraineeServiceImpl;
import org.example.service.impl.TrainerServiceImpl;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TraineeServiceTest {

    private final InMemoryDaos daos = new InMemoryDaos();
    private final TraineeService service = new TraineeServiceImpl(daos.trainees, daos.trainers);

    @Test
    void storesOnlyThePasswordHash() {
        User user = create("John", "Smith").getUser();

        assertNotEquals(user.getRawPassword(), user.getPassword());
        assertTrue(service.authenticate("John.Smith", user.getRawPassword()));
        assertFalse(service.authenticate("John.Smith", "wrong"));
    }

    @Test
    void usernameIsUniqueAcrossTraineesAndTrainers() {
        new TrainerServiceImpl(daos.trainers, daos.trainees, daos.trainingTypes)
                .createTrainer("John", "Smith", InMemoryDaos.FITNESS_ID);

        assertEquals("John.Smith1", create("John", "Smith").getUser().getUsername());
    }

    @Test
    void changesPasswordWhenOldOneIsCorrect() {
        String oldPassword = create("John", "Smith").getUser().getRawPassword();

        service.changePassword("John.Smith", oldPassword, "newPassword");

        assertTrue(service.authenticate("John.Smith", "newPassword"));
        assertFalse(service.authenticate("John.Smith", oldPassword));
    }

    @Test
    void rejectsPasswordChangeWhenOldOneIsWrong() {
        create("John", "Smith");

        assertThrows(ValidationException.class,
                () -> service.changePassword("John.Smith", "wrong", "newPassword"));
    }

    @Test
    void rejectsBlankFirstName() {
        assertThrows(ValidationException.class, () -> create(" ", "Smith"));
    }

    private Trainee create(String firstName, String lastName) {
        return service.createTrainee(firstName, lastName, LocalDate.of(2000, 1, 1), "Tbilisi");
    }
}
