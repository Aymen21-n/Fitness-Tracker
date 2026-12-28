package com.fitness.tracker.controllers;

import com.fitness.tracker.entities.Performance;
import com.fitness.tracker.entities.TrainingProgram;
import com.fitness.tracker.entities.User;
import com.fitness.tracker.repositories.TrainingProgramRepository;
import com.fitness.tracker.services.PerformanceService;
import com.fitness.tracker.security.AppUserPrincipal;
import com.fitness.tracker.services.UserService;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class DashboardController {

    @Autowired
    private TrainingProgramRepository trainingProgramRepository;

    @Autowired
    private PerformanceService performanceService;

    @Autowired
    private UserService userService;

    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String showRootLogin() {
        return "login";
    }

    @PostMapping("/register")
    public String rootRegisterRedirect() {
        return "forward:/auth/register";
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal AppUserPrincipal principal, Model model) {
        User user = userService.findById(principal.getUserId());
        model.addAttribute("user", user);
        model.addAttribute("programs", trainingProgramRepository.findAllByOrderByNameAsc());
        model.addAttribute("today", LocalDate.now());
        return "dashboard";
    }

    @PostMapping("/log-performance")
    public String logPerformance(
            @RequestParam Long programId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate performanceDate,
            @RequestParam Integer durationPerformed,
            @RequestParam(required = false) Double distanceKm,
            @RequestParam(required = false) String notes,
            @AuthenticationPrincipal AppUserPrincipal principal,
            RedirectAttributes redirectAttributes
    ) {
        User user = userService.findById(principal.getUserId());

        try {
            TrainingProgram program = trainingProgramRepository.findById(programId)
                    .orElseThrow(() -> new IllegalArgumentException("Selected training program was not found."));
            Performance performance = buildPerformance(user, program, performanceDate, durationPerformed, distanceKm, notes);
            performanceService.savePerformance(performance);
            redirectAttributes.addFlashAttribute("success", "Performance logged successfully.");
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/dashboard";
    }

    private Performance buildPerformance(
            User user,
            TrainingProgram program,
            LocalDate performanceDate,
            Integer durationPerformed,
            Double distanceKm,
            String notes
    ) {
        Performance performance = new Performance();
        performance.setUser(user);
        performance.setProgram(program);
        performance.setPerformanceDate(performanceDate);
        performance.setDurationPerformed(durationPerformed);
        performance.setDistanceKm(distanceKm);
        performance.setNotes(notes == null || notes.trim().isEmpty() ? null : notes.trim());
        return performance;
    }
}
