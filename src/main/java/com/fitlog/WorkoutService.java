package com.fitlog;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WorkoutService {
    private final WorkoutSessionRepository workoutSessionRepository;

    public WorkoutSession save(WorkoutSession session){
        return workoutSessionRepository.save(session);
    }

    public List<WorkoutSession> findAll(){
        return workoutSessionRepository.findAllByOrderByWorkoutDateAsc();
    }

    public Optional<WorkoutSession> findByDate(LocalDate date){
        return workoutSessionRepository.findByWorkoutDate(date);
    }

    public List<WeeklyCategorySummary> getWeeklyCategorySummary(LocalDate startDate) {
        LocalDate endDate = startDate.plusDays(6);
        Map<WorkoutCategory, Integer> setsByCategory = new EnumMap<>(WorkoutCategory.class);
        Map<WorkoutCategory, Double> volumeByCategory = new EnumMap<>(WorkoutCategory.class);

        workoutSessionRepository.findAll().stream()
                .filter(session -> !session.getWorkoutDate().isBefore(startDate))
                .filter(session -> !session.getWorkoutDate().isAfter(endDate))
                .flatMap(session -> session.getEntries().stream())
                .forEach(entry -> {
                    setsByCategory.merge(entry.getCategory(), entry.getSets().size(), Integer::sum);
                    volumeByCategory.merge(entry.getCategory(), entry.getTotalVolume(), Double::sum);
                });

        List<WeeklyCategorySummary> summaries = new ArrayList<>();
        for (WorkoutCategory category : WorkoutCategory.values()) {
            summaries.add(new WeeklyCategorySummary(
                    category,
                    setsByCategory.getOrDefault(category, 0),
                    volumeByCategory.getOrDefault(category, 0.0)
            ));
        }

        return summaries;
    }

}
