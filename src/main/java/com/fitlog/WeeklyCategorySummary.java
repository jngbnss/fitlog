package com.fitlog;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class WeeklyCategorySummary {
    private WorkoutCategory category;
    private int totalSets;
    private double totalVolume;
}
