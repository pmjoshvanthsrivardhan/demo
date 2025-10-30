package com.example.demo.controller;

import com.example.demo.model.Exercise;
import com.example.demo.repository.ExerciseRepository;
import com.example.demo.repository.WorkoutRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/exercises")
public class ExerciseController {

    private final ExerciseRepository exerciseRepository;
    private final WorkoutRepository workoutRepository;

    public ExerciseController(ExerciseRepository exerciseRepository, WorkoutRepository workoutRepository) {
        this.exerciseRepository = exerciseRepository;
        this.workoutRepository = workoutRepository;
    }

    @GetMapping
    public List<Exercise> all() {
        return exerciseRepository.findAll();
    }

    @GetMapping("/workout/{workoutId}")
    public List<Exercise> byWorkout(@PathVariable Long workoutId) {
        return exerciseRepository.findByWorkoutId(workoutId);
    }

    @PostMapping("/workout/{workoutId}")
    public ResponseEntity<Exercise> createForWorkout(@PathVariable Long workoutId, @RequestBody Exercise exercise) {
        return workoutRepository.findById(workoutId).map(workout -> {
            exercise.setWorkout(workout);
            Exercise saved = exerciseRepository.save(exercise);
            return ResponseEntity.created(URI.create("/api/exercises/" + saved.getId())).body(saved);
        }).orElse(ResponseEntity.notFound().build());
    }
}
