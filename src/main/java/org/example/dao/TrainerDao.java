package org.example.dao;

import org.example.entity.Trainer;
import java.util.List;
import java.util.Optional;

public interface TrainerDao {
    Trainer save(Trainer trainer);
    Optional<Trainer> findByUsername(String username);
    List<Trainer> findAll();
    Trainer update(Trainer trainer);
}