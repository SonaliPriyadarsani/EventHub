package com.eventmanagement.controller;

import org.springframework.beans.factory.annotation.Autowired;
import java.io.IOException;
import java.util.List;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.eventmanagement.model.Event;
import com.eventmanagement.model.Registration;
import com.eventmanagement.service.EventService;
import com.eventmanagement.service.RegistrationService;
import com.eventmanagement.util.CertificateUtil;

@Controller
@RequestMapping("/student")

public class StudentController {

    @Autowired
    private EventService eventService;

    @Autowired
    private RegistrationService registrationService;

    @GetMapping("/dashboard")
    public String studentDashboard(Model model, Authentication authentication) {

        String email = authentication.getName();

        // all upcoming approved events
        List<Event> events = eventService.getApprovedEvents();

        // student registrations
        List<Registration> registrations =
                registrationService.getRegistrationsByUser(email);

        model.addAttribute("events", events);
        model.addAttribute("registrations", registrations);

        model.addAttribute("totalEvents", events.size());
        model.addAttribute("totalRegistrations", registrations.size());

        model.addAttribute("username", email);

        return "student/student-dashboard";
    }    
    @GetMapping("/events")
    public String viewApprovedEvents(Model model) {
        model.addAttribute("events", eventService.getUpcomingEvents());
        return "student/event-list";
    }
   
 
    @GetMapping("/certificate/{registrationId}")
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
