package org.example.dao;

import org.example.entity.Trainee;
import java.util.List;
import java.util.Optional;

public interface TraineeDao {
    Trainee save(Trainee trainee);
    Optional<Trainee> findByUsername(String username);
    List<Trainee> findAll();
    Trainee update(Trainee trainee);
    void delete(Trainee trainee);
}