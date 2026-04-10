package com.eventmanagement.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.eventmanagement.model.Event;
import com.eventmanagement.model.EventStatus;
import com.eventmanagement.model.Role;

public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findByStatus(EventStatus status);

    List<Event> findByCreatedByEmail(String email);
    
    List<Event> findByCreatedByRoleAndStatus(Role role, EventStatus status);
    
    List<Event> findByStatusAndTitleContainingIgnoreCase(EventStatus status, String title);

    List<Event> findByStatusAndCategory(EventStatus status, String category);

    List<Event> findByStatusAndDate(EventStatus status, LocalDate date);
    List<Event> findByStatusAndDateGreaterThanEqual(EventStatus status, LocalDate date);
}
