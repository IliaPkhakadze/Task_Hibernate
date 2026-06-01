package org.example.dao;

import org.example.entity.Training;
import java.util.List;

public interface TrainingDao {
    Training save(Training training);
    List<Training> findAll();
}