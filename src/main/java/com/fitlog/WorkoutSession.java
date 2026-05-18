package com.fitlog;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
@Entity
@Getter
@Setter
@NoArgsConstructor
public class WorkoutSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate workoutDate;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "workout_session_id")
    private List<WorkoutEntry> entries = new ArrayList<>();
    private String memo;

    public double getTotalVolume(){
        return entries.stream()
                .mapToDouble(WorkoutEntry::getTotalVolume)
                .sum();
    }
}
