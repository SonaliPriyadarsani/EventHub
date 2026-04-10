package com.eventmanagement.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.eventmanagement.model.Event;
import com.eventmanagement.model.Feedback;
import com.eventmanagement.model.User;
import com.eventmanagement.repository.EventRepository;
import com.eventmanagement.repository.FeedbackRepository;
import com.eventmanagement.repository.RegistrationRepository;
import com.eventmanagement.repository.UserRepository;

@Service
public class FeedbackServiceImpl implements FeedbackService {

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EventRepository eventRepository;
    
    @Autowired
    private RegistrationRepository registrationRepository;

    @Override
    public void submitFeedback(Long eventId, String userEmail,
                               int rating, String comments) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        // ✅ Check if user registered
        boolean isRegistered = registrationRepository
                .existsByUserAndEvent(user, event);

        if (!isRegistered) {
            throw new RuntimeException("You must register for event before giving feedback");
        }

        // ✅ Prevent duplicate feedback
        boolean alreadyGiven = feedbackRepository
                .existsByUserAndEvent(user, event);

        if (alreadyGiven) {
            throw new RuntimeException("Feedback already submitted");
        }

        // ✅ Validate rating
        if (rating < 1 || rating > 5) {
            throw new RuntimeException("Rating must be between 1 and 5");
        }

        Feedback feedback = new Feedback(user, event, rating, comments);
        feedbackRepository.save(feedback);
    }
    @Override
    public List<Feedback> getFeedbackByEvent(Long eventId) {

        Event event = eventRepository.findById(eventId).orElse(null);
        return feedbackRepository.findByEvent(event);
    }
    
    @Override
    public void saveFeedback(Feedback feedback) {
        feedbackRepository.save(feedback);
    }
    @Override
    public Double getAverageRating(Long eventId) {
        Event event = eventRepository.findById(eventId).orElse(null);
        return feedbackRepository.getAverageRatingByEvent(event);
    }
}
