package com.eventmanagement.controller;

import org.springframework.beans.factory.annotation.Autowired;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.eventmanagement.model.Event;
import com.eventmanagement.model.Registration;
import com.eventmanagement.service.EventService;
import com.eventmanagement.service.RegistrationService;
import com.eventmanagement.util.CertificateUtil;
import com.eventmanagement.util.SecurityUtil;

@Controller
public class StudentController {

    @Autowired
    private EventService eventService;

    @Autowired
    private RegistrationService registrationService;

    @GetMapping("/student/dashboard")
    public String studentDashboard(Model model, Authentication authentication) {

        String email = authentication.getName();

        // all upcoming approved events
        List<Event> events = eventService.getApprovedUpcomingEvents();

        // student registrations
        List<Registration> registrations =
                registrationService.getRegistrationsByUser(email);

        model.addAttribute("events", events);
        model.addAttribute("registrations", registrations);

        model.addAttribute("totalEvents", events.size());
        model.addAttribute("totalRegistrations", registrations.size());

        model.addAttribute("username", email);

        return "student/student-dashboard";
    }    @GetMapping("/student/events")
    public String viewApprovedEvents(Model model) {
        model.addAttribute("events", eventService.getApprovedUpcomingEvents());
        return "student/event-list";
    }

    @PostMapping("/student/register/{id}")
    public String registerEvent(@PathVariable Long id) {

        Event event = eventService.getEventById(id);

        if(event.getDate().isBefore(LocalDate.now())) {
            return "redirect:/student/events?error=expired";
        }

        String studentEmail = SecurityUtil.getLoggedInUserEmail();
        registrationService.register(id, studentEmail);

        return "redirect:/student/my-registrations";
    }

    @GetMapping("/student/feedback")
    public String feedbackForm() {
        return "student/feedback-form";
    }
    @GetMapping("/student/certificate/{registrationId}")
    public void downloadCertificate(@PathVariable Long registrationId,
                                    HttpServletResponse response) throws IOException {

        Registration registration =
                registrationService.getRegistrationById(registrationId);

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition",
                "attachment; filename=certificate.pdf");

        CertificateUtil.generateCertificate(
                registration.getUser().getName(),
                registration.getEvent().getTitle(),
                registration.getEvent().getDate().toString(),
                registration.getEvent().getVenue(),
                response.getOutputStream()
        );
    }

}
