package com.eventmanagement.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.eventmanagement.service.RegistrationService;

@Controller
@RequestMapping("/student")
public class RegistrationController {

    @Autowired
    private RegistrationService registrationService;

    @PostMapping("/register")
    public String registerEvent(@RequestParam Long eventId,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {

        try {
            registrationService.registerForEvent(eventId, authentication.getName());
            redirectAttributes.addFlashAttribute("success", "Registered successfully!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/student/events";
    }

    @GetMapping("/my-registrations")
    public String myRegistrations(Authentication authentication, Model model) {

        model.addAttribute("registrations",
                registrationService.getRegistrationsByUser(authentication.getName()));

        return "student/my-registrations";
    }
}