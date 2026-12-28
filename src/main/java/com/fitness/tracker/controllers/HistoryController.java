package com.fitness.tracker.controllers;

import com.fitness.tracker.entities.TrainingProgram;
import com.fitness.tracker.entities.User;
import com.fitness.tracker.repositories.TrainingProgramRepository;
import com.fitness.tracker.security.AppUserPrincipal;
import com.fitness.tracker.services.PerformanceService;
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
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class HistoryController {

    @Autowired
    private TrainingProgramRepository trainingProgramRepository;

    @Autowired
    private PerformanceService performanceService;

    @Autowired
    private UserService userService;

    @GetMapping("/log-performance-page")
    public String showLogPerformancePage(@AuthenticationPrincipal AppUserPrincipal principal, Model model) {
        User user = ControllerSupport.getLoggedInUser(principal, userService);
        model.addAttribute("user", user);
        model.addAttribute("programs", trainingProgramRepository.findAllByOrderByNameAsc());
        model.addAttribute("today", LocalDate.now());
        return "logPerformance";
    }

    @PostMapping("/save-performance-page")
    public String savePerformancePage(
            @Valid @org.springframework.web.bind.annotation.ModelAttribute PerformanceForm form,
            BindingResult result,
            @AuthenticationPrincipal AppUserPrincipal principal,
            RedirectAttributes redirectAttributes
    ) {
        User user = ControllerSupport.getLoggedInUser(principal, userService);

        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", result.getFieldErrors().stream()
                    .map(org.springframework.validation.FieldError::getDefaultMessage).distinct()
                    .collect(java.util.stream.Collectors.joining(" ")));
            return "redirect:/log-performance-page";
        }

        try {
            TrainingProgram program = trainingProgramRepository.findById(form.getProgramId())
                    .orElseThrow(() -> new IllegalArgumentException("Selected training program was not found."));
            ControllerSupport.savePerformance(user, program, form.getPerformanceDate(), form.getDurationPerformed(), form.getDistanceKm(), form.getNotes(), performanceService);
            redirectAttributes.addFlashAttribute("success", "Performance logged successfully.");
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
            return "redirect:/log-performance-page";
        }
        return "redirect:/history";
    }

    @GetMapping("/history")
    public String history(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Long programId,
            @AuthenticationPrincipal AppUserPrincipal principal,
            Model model
    ) {
        User user = ControllerSupport.getLoggedInUser(principal, userService);

        model.addAttribute("user", user);
        model.addAttribute("programs", trainingProgramRepository.findAllByOrderByNameAsc());
        model.addAttribute("performances", performanceService.getUserPerformancesWithFilters(user, startDate, endDate, programId));
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("programId", programId);
        model.addAttribute("today", LocalDate.now());
        return "history";
    }

    @PostMapping("/history/{id}/edit")
    public String editPerformance(
            @org.springframework.web.bind.annotation.PathVariable Long id,
            @Valid @org.springframework.web.bind.annotation.ModelAttribute PerformanceForm form,
            BindingResult result,
            @AuthenticationPrincipal AppUserPrincipal principal,
            RedirectAttributes redirectAttributes
    ) {
        User user = ControllerSupport.getLoggedInUser(principal, userService);
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", result.getFieldErrors().stream()
                    .map(org.springframework.validation.FieldError::getDefaultMessage).distinct()
                    .collect(java.util.stream.Collectors.joining(" ")));
            return "redirect:/history";
        }
        try {
            performanceService.updateUserPerformance(id, user, form.getProgramId(), form.getPerformanceDate(),
                    form.getDurationPerformed(), form.getDistanceKm(), form.getNotes());
        } catch (java.util.NoSuchElementException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
            return "redirect:/history";
        }
        redirectAttributes.addFlashAttribute("success", "Performance updated successfully.");
        return "redirect:/history";
    }

    @PostMapping("/history/{id}/delete")
    public String deletePerformance(
            @org.springframework.web.bind.annotation.PathVariable Long id,
            @AuthenticationPrincipal AppUserPrincipal principal,
            RedirectAttributes redirectAttributes
    ) {
        User user = ControllerSupport.getLoggedInUser(principal, userService);
        if (!performanceService.deleteUserPerformance(id, user)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        redirectAttributes.addFlashAttribute("success", "Performance deleted successfully.");
        return "redirect:/history";
    }

}
