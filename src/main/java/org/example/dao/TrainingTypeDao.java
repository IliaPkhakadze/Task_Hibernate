package org.example.dao;

import org.example.entity.TrainingType;
import java.util.List;
import java.util.Optional;

public interface TrainingTypeDao {
    TrainingType save(TrainingType trainingType);
    Optional<TrainingType> findById(Long id);
    Optional<TrainingType> findByName(String name);
    List<TrainingType> findAll();
}