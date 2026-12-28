package com.fitness.tracker.controllers;

import com.fitness.tracker.entities.Performance;
import com.fitness.tracker.entities.TrainingProgram;
import com.fitness.tracker.entities.User;
import com.fitness.tracker.security.AppUserPrincipal;
import com.fitness.tracker.services.PerformanceService;
import com.fitness.tracker.services.UserService;
import java.time.LocalDate;

final class ControllerSupport {

    private ControllerSupport() {
    }

    static User getLoggedInUser(AppUserPrincipal principal, UserService userService) {
        return userService.findById(principal.getUserId());
    }

    static void savePerformance(
            User user,
            TrainingProgram program,
            LocalDate performanceDate,
            Integer durationPerformed,
            Double distanceKm,
            String notes,
            PerformanceService performanceService
    ) {
        Performance performance = new Performance();
        performance.setUser(user);
        performance.setProgram(program);
        performance.setPerformanceDate(performanceDate);
        performance.setDurationPerformed(durationPerformed);
        performance.setDistanceKm(distanceKm);
        performance.setNotes(notes == null || notes.trim().isEmpty() ? null : notes.trim());
        performanceService.savePerformance(performance);
    }
}
