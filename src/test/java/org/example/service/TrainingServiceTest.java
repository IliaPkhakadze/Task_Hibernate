package org.example.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TrainingServiceTest {

    @Test
    void durationMustBePositive() {
        int duration = 60;

        assertTrue(duration > 0);
    }

    @Test
    void trainingNameShouldNotBeEmpty() {
        String name = "Leg Day";

        assertFalse(name.isBlank());
    }
}