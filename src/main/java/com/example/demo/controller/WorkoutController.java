package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.model.Workout;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WorkoutRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/workouts")
public class WorkoutController {

    private final WorkoutRepository workoutRepository;
    private final UserRepository userRepository;

    public WorkoutController(WorkoutRepository workoutRepository, UserRepository userRepository) {
        this.workoutRepository = workoutRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<Workout> all() {
        return workoutRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<Workout> create(@RequestBody Workout workout) {
        Workout saved = workoutRepository.save(workout);
        return ResponseEntity.created(URI.create("/api/workouts/" + saved.getId())).body(saved);
    }

    @GetMapping("/user/{userId}")
    public List<Workout> byUser(@PathVariable Long userId) {
        return workoutRepository.findByUserId(userId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Workout> get(@PathVariable Long id) {
        return workoutRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/user/{userId}")
    public ResponseEntity<Workout> createForUser(@PathVariable Long userId, @RequestBody Workout workout) {
        return userRepository.findById(userId).map(user -> {
            workout.setUser(user);
            Workout saved = workoutRepository.save(workout);
            return ResponseEntity.created(URI.create("/api/workouts/" + saved.getId())).body(saved);
        }).orElse(ResponseEntity.notFound().build());
    }
}
