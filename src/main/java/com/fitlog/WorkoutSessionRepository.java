package com.fitlog;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WorkoutSessionRepository extends JpaRepository<WorkoutSession,Long> {
    Optional<WorkoutSession>findByWorkoutDate(LocalDate workoutDate);
    List<WorkoutSession> findAllByOrderByWorkoutDateAsc();
}
