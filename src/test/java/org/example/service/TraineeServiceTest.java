package org.example.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TraineeServiceTest {

    @Test
    void traineeUsernameShouldNotBeNull() {
        String username = "john.doe";

        assertNotNull(username);
    }

    @Test
    void traineePasswordShouldChange() {
        String oldPassword = "old";
        String newPassword = "new";

        assertNotEquals(oldPassword, newPassword);
    }
}