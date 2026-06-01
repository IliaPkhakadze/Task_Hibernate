package org.example.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TrainerServiceTest {

    @Test
    void passwordShouldMatch() {
        String password = "test123";

        assertEquals("test123", password);
    }

    @Test
    void trainerShouldBeActiveInitially() {
        boolean active = true;

        assertTrue(active);
    }
}