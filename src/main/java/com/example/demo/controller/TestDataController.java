package com.example.demo.controller;

import com.example.demo.model.Exercise;
import com.example.demo.model.User;
import com.example.demo.model.Workout;
import com.example.demo.repository.ExerciseRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WorkoutRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/test")
public class TestDataController {

    private final UserRepository userRepository;
    private final WorkoutRepository workoutRepository;
    private final ExerciseRepository exerciseRepository;

    public TestDataController(UserRepository userRepository, WorkoutRepository workoutRepository, ExerciseRepository exerciseRepository) {
        this.userRepository = userRepository;
        this.workoutRepository = workoutRepository;
        this.exerciseRepository = exerciseRepository;
    }

    @PostMapping("/sample-data")
    public ResponseEntity<String> createSample() {
        User u1 = new User("Alice","alice@example.com");
        User u2 = new User("Bob","bob@example.com");
        userRepository.save(u1);
        userRepository.save(u2);

        Workout w1 = new Workout(LocalDateTime.now().minusDays(1),45,"Leg day");
        w1.setUser(u1);
        workoutRepository.save(w1);

        Exercise e1 = new Exercise("Squat",4,8,80.0);
        e1.setWorkout(w1);
        exerciseRepository.save(e1);

        Workout w2 = new Workout(LocalDateTime.now(),30,"Cardio");
        w2.setUser(u2);
        workoutRepository.save(w2);

        return ResponseEntity.ok("sample data created");
    }

    @DeleteMapping("/clear")
    public ResponseEntity<String> clearAll() {
        exerciseRepository.deleteAll();
        workoutRepository.deleteAll();
        userRepository.deleteAll();
        return ResponseEntity.ok("cleared");
    }
}
