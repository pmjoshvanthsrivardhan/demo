package com.example.demo.dto;

import java.time.LocalDateTime;
import java.util.List;

public class WorkoutDto {
    public Long id;
    public LocalDateTime startTime;
    public int durationMinutes;
    public String notes;
    public List<ExerciseDto> exercises;
}
