package com.example.demo.service;

import com.example.demo.model.Workout;
import com.example.demo.repository.WorkoutRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class WorkoutService {
    private final WorkoutRepository workoutRepository;

    public WorkoutService(WorkoutRepository workoutRepository) {
        this.workoutRepository = workoutRepository;
    }

    public List<Workout> all() { return workoutRepository.findAll(); }
    public Optional<Workout> findById(Long id) { return workoutRepository.findById(id); }
    public Workout create(Workout workout) { return workoutRepository.save(workout); }
    public List<Workout> findByUserId(Long userId) { return workoutRepository.findByUserId(userId); }
}
