package com.eventmanagement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.eventmanagement.model.Event;
import com.eventmanagement.model.Feedback;
import com.eventmanagement.model.User;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    List<Feedback> findByEvent(Event event);
    boolean existsByUserAndEvent(User user, Event event);
    @Query("SELECT AVG(f.rating) FROM Feedback f WHERE f.event = :event")
    Double getAverageRatingByEvent(Event event);
}
