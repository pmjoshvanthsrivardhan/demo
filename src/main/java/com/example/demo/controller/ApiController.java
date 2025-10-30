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
import java.util.*;
import java.util.stream.Collectors;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api-url")
public class ApiController {

    private final UserRepository userRepository;
    private final WorkoutRepository workoutRepository;
    private final ExerciseRepository exerciseRepository;

    public ApiController(UserRepository userRepository, WorkoutRepository workoutRepository, ExerciseRepository exerciseRepository) {
        this.userRepository = userRepository;
        this.workoutRepository = workoutRepository;
        this.exerciseRepository = exerciseRepository;
    }

    // simple ping
    @GetMapping("/ping")
    public String ping() {
        return "pong";
    }

    // export all data as JSON
    @GetMapping("/export")
    public Map<String, Object> exportAll() {
        Map<String,Object> out = new HashMap<>();
        out.put("users", userRepository.findAll());
        out.put("workouts", workoutRepository.findAll());
        out.put("exercises", exerciseRepository.findAll());
        return out;
    }

    // basic stats
    @GetMapping("/stats")
    public Map<String, Object> stats() {
        Map<String,Object> m = new HashMap<>();
        m.put("users", userRepository.count());
        m.put("workouts", workoutRepository.count());
        m.put("exercises", exerciseRepository.count());
        return m;
    }

    // search users by name or email (case-insensitive, contains)
    @GetMapping("/search/users")
    public List<User> searchUsers(@RequestParam("q") String q) {
        String ql = q.toLowerCase(Locale.ROOT);
        return userRepository.findAll().stream()
                .filter(u -> (u.getName() != null && u.getName().toLowerCase(Locale.ROOT).contains(ql))
                        || (u.getEmail() != null && u.getEmail().toLowerCase(Locale.ROOT).contains(ql)))
                .collect(Collectors.toList());
    }

    // recent workouts in last N days (default 7)
    @GetMapping("/recent-workouts")
    public List<Workout> recentWorkouts(@RequestParam(value = "days", defaultValue = "7") int days) {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(days);
        return workoutRepository.findAll().stream()
                .filter(w -> w.getStartTime() != null && w.getStartTime().isAfter(cutoff))
                .collect(Collectors.toList());
    }

    // delete everything
    @DeleteMapping("/clear-all")
    public ResponseEntity<String> clearAll() {
        exerciseRepository.deleteAll();
        workoutRepository.deleteAll();
        userRepository.deleteAll();
        return ResponseEntity.ok("all cleared");
    }

    // import simple payload
    @PostMapping("/import")
    public ResponseEntity<String> importData(@RequestBody Map<String, Object> payload) {
        // expected payload: { users: [ { name, email, workouts: [ { startTime, durationMinutes, notes, exercises: [ { name, setsCount, repsPerSet, weightKg } ] } ] } ] }
        Object usersObj = payload.get("users");
        if (!(usersObj instanceof List)) return ResponseEntity.badRequest().body("invalid payload");

        List<?> usersList = (List<?>) usersObj;
        for (Object uo : usersList) {
            if (!(uo instanceof Map)) continue;
            Map<?,?> um = (Map<?,?>) uo;
            String name = Objects.toString(um.get("name"), null);
            String email = Objects.toString(um.get("email"), null);
            User user = new User(name, email);
            userRepository.save(user);

            Object wobj = um.get("workouts");
            if (wobj instanceof List) {
                for (Object wo : (List<?>) wobj) {
                    if (!(wo instanceof Map)) continue;
                    Map<?,?> wm = (Map<?,?>) wo;
                    String st = Objects.toString(wm.get("startTime"), null);
                    LocalDateTime start = null;
                    try { if (st != null) start = LocalDateTime.parse(st); } catch (Exception ignored) {}
                    int duration = wm.get("durationMinutes") instanceof Number ? ((Number)wm.get("durationMinutes")).intValue() : 0;
                    String notes = Objects.toString(wm.get("notes"), null);
                    Workout workout = new Workout(start, duration, notes);
                    workout.setUser(user);
                    workoutRepository.save(workout);

                    Object exobj = wm.get("exercises");
                    if (exobj instanceof List) {
                        for (Object eo : (List<?>) exobj) {
                            if (!(eo instanceof Map)) continue;
                            Map<?,?> em = (Map<?,?>) eo;
                            String en = Objects.toString(em.get("name"), null);
                            int sets = em.get("setsCount") instanceof Number ? ((Number)em.get("setsCount")).intValue() : 0;
                            int reps = em.get("repsPerSet") instanceof Number ? ((Number)em.get("repsPerSet")).intValue() : 0;
                            double w = em.get("weightKg") instanceof Number ? ((Number)em.get("weightKg")).doubleValue() : 0.0;
                            Exercise ex = new Exercise(en, sets, reps, w);
                            ex.setWorkout(workout);
                            exerciseRepository.save(ex);
                        }
                    }
                }
            }
        }

        return ResponseEntity.ok("imported");
    }
}
