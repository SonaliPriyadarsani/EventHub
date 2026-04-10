package com.eventmanagement.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.eventmanagement.service.FeedbackService;

@Controller
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    // Show feedback form
    @GetMapping("/student/feedback/{eventId}")
    public String feedbackForm(@PathVariable Long eventId, Model model) {
        model.addAttribute("eventId", eventId);
        return "student/feedback-form";
    }

    // Submit feedback (ONLY ONE METHOD)
    @PostMapping("/student/submit-feedback")
    public String submitFeedback(@RequestParam Long eventId,
                                 @RequestParam int rating,
                                 @RequestParam String comments,
                                 Authentication authentication,
                                 Model model) {

        try {
            feedbackService.submitFeedback(
                    eventId,
                    authentication.getName(),
                    rating,
                    comments
            );
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("eventId", eventId);
            return "student/feedback-form";
        }

        return "redirect:/student/dashboard";
    }

    // Admin view feedback
    @GetMapping("/admin/feedback/{eventId}")
    public String viewFeedback(@PathVariable Long eventId, Model model) {

        model.addAttribute("feedbackList",
                feedbackService.getFeedbackByEvent(eventId));

        model.addAttribute("avgRating",
                feedbackService.getAverageRating(eventId));

        return "admin/view-feedback";
    }
}