package com.fitness.tracker.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fitness.tracker.entities.Performance;
import com.fitness.tracker.entities.TrainingProgram;
import com.fitness.tracker.entities.User;
import com.fitness.tracker.repositories.PerformanceRepository;
import com.fitness.tracker.repositories.TrainingProgramRepository;
import com.fitness.tracker.repositories.UserRepository;
import java.time.LocalDate;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class PerformanceServiceImplTest {

    @Autowired
    private PerformanceService performanceService;
    @Autowired
    private PerformanceRepository performanceRepository;
    @Autowired
    private TrainingProgramRepository trainingProgramRepository;
    @Autowired
    private UserRepository userRepository;

    private User user;
    private TrainingProgram program;

    @BeforeEach
    void setUp() {
        user = userRepository.save(new User(null, "athlete", "athlete@example.com", "encoded", null));
        program = trainingProgramRepository.save(new TrainingProgram(null, "Run", "Cardio", 30, "Easy"));
    }

    @Test
    void savePerformancePersistsValidWorkoutAndRejectsInvalidInput() {
        Performance saved = performanceService.savePerformance(performance(LocalDate.now(), 30, 5.0, "steady"));

        assertThat(saved.getId()).isNotNull();
        assertThat(performanceRepository.count()).isEqualTo(1);
        assertThatThrownBy(() -> performanceService.savePerformance(null))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("Performance is required.");

        Performance missingUser = performance(LocalDate.now(), 30, 5.0, null);
        missingUser.setUser(null);
        assertThatThrownBy(() -> performanceService.savePerformance(missingUser))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("A logged-in user is required.");
        Performance missingProgram = performance(LocalDate.now(), 30, 5.0, null);
        missingProgram.setProgram(new TrainingProgram());
        assertThatThrownBy(() -> performanceService.savePerformance(missingProgram))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("Training program is required.");
        Performance missingDate = performance(null, 30, 5.0, null);
        assertThatThrownBy(() -> performanceService.savePerformance(missingDate))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("Performance date is required.");
        Performance missingDuration = performance(LocalDate.now(), null, 5.0, null);
        assertThatThrownBy(() -> performanceService.savePerformance(missingDuration))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("Duration performed must be at least 1 minute.");
    }

    @Test
    void updateAndDeleteAreScopedToUser() {
        Performance saved = performanceService.savePerformance(performance(LocalDate.now(), 30, 5.0, "old"));
        Performance updated = performanceService.updateUserPerformance(saved.getId(), user, program.getId(),
                LocalDate.now().minusDays(1), 45, 8.5, "  new note  ");

        assertThat(updated.getDurationPerformed()).isEqualTo(45);
        assertThat(updated.getDistanceKm()).isEqualTo(8.5);
        assertThat(updated.getNotes()).isEqualTo("new note");
        assertThat(performanceService.deleteUserPerformance(saved.getId(), user)).isTrue();
        assertThat(performanceService.deleteUserPerformance(saved.getId(), user)).isFalse();
        assertThatThrownBy(() -> performanceService.updateUserPerformance(999L, user, program.getId(),
                LocalDate.now(), 10, null, null)).isInstanceOf(NoSuchElementException.class);
        Performance another = performanceService.savePerformance(performance(LocalDate.now(), 10, null, null));
        assertThatThrownBy(() -> performanceService.updateUserPerformance(another.getId(), user, 999L,
                LocalDate.now(), 10, null, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Selected training program was not found.");
    }

    @Test
    void listsFiltersAndSummaryCalculateWorkoutStats() {
        Performance old = performanceService.savePerformance(performance(LocalDate.now().minusDays(12), 20, 2.0, null));
        Performance recent = performanceService.savePerformance(performance(LocalDate.now().minusDays(1), 40, 8.0, null));

        assertThat(performanceService.getUserPerformances(user)).hasSize(2);
        assertThat(performanceService.getUserPerformances(null)).isEmpty();
        assertThat(performanceService.getUserPerformancesWithFilters(user, null, null, null))
                .extracting(Performance::getId).containsExactly(recent.getId(), old.getId());
        assertThat(performanceService.getUserPerformancesWithFilters(user, LocalDate.now(),
                LocalDate.now().minusDays(20), program.getId())).containsExactly(recent);
        assertThat(performanceService.getUserPerformancesWithFilters(user, null, null, 999L)).isEmpty();
        assertThat(performanceService.getUserPerformancesWithFilters(null, null, null, null)).isEmpty();
        assertThat(performanceService.getAverageDuration(user)).isEqualTo(30.0);
        assertThat(performanceService.getSummary(user)).isEqualTo(new PerformanceSummary(2, 60, 10.0, 30.0, 1));
        assertThat(performanceService.getAverageDuration(null)).isEqualTo(0.0);
        assertThat(performanceService.getSummary(null)).isEqualTo(new PerformanceSummary(0, 0, 0.0, 0.0, 0));
    }

    private Performance performance(LocalDate date, Integer duration, Double distance, String notes) {
        return new Performance(null, user, program, date, duration, distance, notes);
    }
}
