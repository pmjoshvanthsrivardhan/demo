package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
public class Exercise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private int setsCount;
    private int repsPerSet;
    private double weightKg;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    private Workout workout;

    public Exercise() {}

    public Exercise(String name, int setsCount, int repsPerSet, double weightKg) {
        this.name = name;
        this.setsCount = setsCount;
        this.repsPerSet = repsPerSet;
        this.weightKg = weightKg;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getSetsCount() { return setsCount; }
    public void setSetsCount(int setsCount) { this.setsCount = setsCount; }

    public int getRepsPerSet() { return repsPerSet; }
    public void setRepsPerSet(int repsPerSet) { this.repsPerSet = repsPerSet; }

    public double getWeightKg() { return weightKg; }
    public void setWeightKg(double weightKg) { this.weightKg = weightKg; }

    public Workout getWorkout() { return workout; }
    public void setWorkout(Workout workout) { this.workout = workout; }
}
