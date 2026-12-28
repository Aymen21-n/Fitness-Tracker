package com.fitness.tracker.services;

public record PerformanceSummary(
        long totalWorkouts,
        long totalMinutes,
        double totalDistanceKm,
        double averageDurationMinutes,
        long workoutsLast7Days
) {
}
