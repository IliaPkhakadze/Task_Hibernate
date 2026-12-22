package org.example.service;

import org.example.dao.TraineeDao;
import org.example.dao.TrainerDao;
import org.example.dao.TrainingDao;
import org.example.dao.TrainingTypeDao;
import org.example.entity.Trainee;
import org.example.entity.Trainer;
import org.example.entity.Training;
import org.example.entity.TrainingType;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Simple DAO replacements, so the services can be tested without a database. */
class InMemoryDaos {

    static final long FITNESS_ID = 1L;

    final Trainees trainees = new Trainees();
    final Trainers trainers = new Trainers();
    final Trainings trainings = new Trainings();
    final TrainingTypes trainingTypes = new TrainingTypes();

    static class Trainees implements TraineeDao {
        private final List<Trainee> saved = new ArrayList<>();

        public Trainee save(Trainee trainee) { saved.add(trainee); return trainee; }
        public Optional<Trainee> findByUsername(String username) {
            return saved.stream().filter(t -> t.getUser().getUsername().equals(username)).findFirst();
        }
        public List<Trainee> findAll() { return saved; }
        public Trainee update(Trainee trainee) { return trainee; }
        public void delete(Trainee trainee) { saved.remove(trainee); }
    }

    static class Trainers implements TrainerDao {
        private final List<Trainer> saved = new ArrayList<>();

        public Trainer save(Trainer trainer) { saved.add(trainer); return trainer; }
        public Optional<Trainer> findByUsername(String username) {
            return saved.stream().filter(t -> t.getUser().getUsername().equals(username)).findFirst();
        }
        public List<Trainer> findAll() { return saved; }
        public Trainer update(Trainer trainer) { return trainer; }
    }

    static class Trainings implements TrainingDao {
        private final List<Training> saved = new ArrayList<>();

        public Training save(Training training) { saved.add(training); return training; }
        public List<Training> findAll() { return saved; }
    }

    static class TrainingTypes implements TrainingTypeDao {
        private final TrainingType fitness = new TrainingType("Fitness");

        public TrainingType save(TrainingType trainingType) { return trainingType; }
        public Optional<TrainingType> findById(Long id) {
            return id == FITNESS_ID ? Optional.of(fitness) : Optional.empty();
        }
        public Optional<TrainingType> findByName(String name) { return Optional.of(fitness); }
        public List<TrainingType> findAll() { return List.of(fitness); }
    }
}
