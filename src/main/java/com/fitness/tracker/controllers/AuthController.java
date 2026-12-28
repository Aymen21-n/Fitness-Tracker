package com.fitness.tracker.controllers;

import com.fitness.tracker.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;

@Controller
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public String register(
            @Valid @org.springframework.web.bind.annotation.ModelAttribute RegistrationForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (result.hasErrors()) {
            model.addAttribute("validationErrors", result.getAllErrors());
            model.addAttribute("registerUsername", form.getUsername());
            model.addAttribute("registerEmail", form.getEmail());
            return "login";
        }
        if (!form.getPassword().equals(form.getConfirmPassword())) {
            model.addAttribute("error", "Passwords do not match.");
            model.addAttribute("registerUsername", form.getUsername());
            model.addAttribute("registerEmail", form.getEmail());
            return "login";
        }

        try {
            userService.register(form.getUsername(), form.getEmail(), form.getPassword());
            redirectAttributes.addFlashAttribute("success", "Registration successful. Please log in.");
            return "redirect:/login";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("error", exception.getMessage());
            model.addAttribute("registerUsername", form.getUsername());
            model.addAttribute("registerEmail", form.getEmail());
            return "login";
        }
    }

}
