package com.fitlog;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
@Entity
@Setter
@Getter
@NoArgsConstructor
public class WorkoutEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private WorkoutCategory category;
    private String exerciseName;

    @OneToMany(cascade = CascadeType.ALL,orphanRemoval = true)
    @JoinColumn(name = "workout_entry_id")
    private List<WorkoutSet>sets = new ArrayList<>();
    private Integer cardioMinutes;
    private Double cardioDistanceKm;

    public double getTotalVolume(){
        return sets.stream()
                .mapToDouble(WorkoutSet::getVolume)
                .sum();
    }
}
