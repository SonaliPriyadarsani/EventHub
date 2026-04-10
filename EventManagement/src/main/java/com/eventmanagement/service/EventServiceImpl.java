package com.eventmanagement.service;

import java.time.LocalDate;
import java.util.List;



import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.eventmanagement.model.Event;
import com.eventmanagement.model.EventStatus;
import com.eventmanagement.model.Registration;
import com.eventmanagement.model.Role;
import com.eventmanagement.model.User;
import com.eventmanagement.repository.EventRepository;
import com.eventmanagement.repository.RegistrationRepository;
import com.eventmanagement.repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class EventServiceImpl implements EventService {

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private RegistrationRepository registrationRepository;

    @Autowired
    private EmailService emailService;
    
    @Override
    public Event createEvent(Event event, String creatorEmail) {

        User creator = userRepository.findByEmail(creatorEmail).orElse(null);

        event.setCreatedBy(creator);
        event.setStatus(EventStatus.PENDING);
        event.setAvailableSeats(event.getCapacity());

        Event savedEvent = eventRepository.save(event);

        List<User> admins = userRepository.findByRole(Role.ADMIN);

        for (User admin : admins) {
            emailService.sendEmail(
                    admin.getEmail(),
                    "New Event Approval Required",
                    "Hello Admin,\n\n" +
                    "A new event has been created and requires your approval.\n\n" +
                    "Event Title: " + event.getTitle() + "\n" +
                    "Category: " + event.getCategory() + "\n" +
                    "Date: " + event.getDate() + "\n" +
                    "Created By: " + creator.getName() + "\n\n" +
                    "Please login to approve/reject the event.\n\n" +
                    "Link: http://localhost:8080"
            );
        }

        return savedEvent;
    }    @Override
    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    @Override
    public List<Event> getApprovedEvents() {
        return eventRepository.findByStatus(EventStatus.APPROVED);
    }


    @Override
    public Event approveEvent(Long eventId) {

        Event event = eventRepository.findById(eventId).orElseThrow();

        event.setStatus(EventStatus.APPROVED);

        Event updatedEvent = eventRepository.save(event);

        User coordinator = event.getCreatedBy();

        if (coordinator != null) {
            emailService.sendEmail(
                    coordinator.getEmail(),
                    "Event Approved 🎉",
                    "Hello " + coordinator.getName() + ",\n\n" +
                    "Your event has been APPROVED by Admin.\n\n" +
                    "Event Details:\n" +
                    "Title: " + event.getTitle() + "\n" +
                    "Category: " + event.getCategory() + "\n" +
                    "Date: " + event.getDate() + "\n\n" +
                    "Now students can view and register for your event.\n\n" +
                    "Thank you!"
            );
        }

        List<User> students = userRepository.findByRole(Role.STUDENT);

        for (User student : students) {
            emailService.sendEmail(
                    student.getEmail(),
                    "New Event Available 📢",
                    "Hello " + student.getName() + ",\n\n" +
                    "A new event has been approved and is now open for registration.\n\n" +
                    "Event Details:\n" +
                    "Title: " + event.getTitle() + "\n" +
                    "Category: " + event.getCategory() + "\n" +
                    "Date: " + event.getDate() + "\n\n" +
                    "Click below to view/register:\n" +
                    "http://localhost:8080\n\n" +
                    "Don't miss it!"
            );
        }

        return updatedEvent;
    }    @Override
    public Event rejectEvent(Long eventId) {
        Event event = eventRepository.findById(eventId).orElse(null);
        if (event != null) {
            event.setStatus(EventStatus.REJECTED);
            return eventRepository.save(event);
        }
        return null;
    }

    @Override
    public void deleteEvent(Long id) {
        eventRepository.deleteById(id);
    }
    
    @Transactional
    @Override
    public void deleteUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // delete events first
        eventRepository.deleteAll(user.getCreatedEvents());

        // then delete user
        userRepository.delete(user);
    }

    @Override
    public Event getEventById(Long eventId) {
        return eventRepository.findById(eventId).orElse(null);
    }

    @Override
    public List<Event> getEventsByCoordinator(String email) {
        return eventRepository.findByCreatedByEmail(email);
    }

       @Override
       public List<Event> getCoordinatorPendingEvents() {
           return eventRepository
               .findByCreatedByRoleAndStatus(Role.COORDINATOR, EventStatus.PENDING);
       }

       @Override
       public void saveEvent(Event event, User coordinator) {
           event.setCreatedBy(coordinator);
           event.setStatus(EventStatus.PENDING);
           eventRepository.save(event);
       }
       
       @Override
       public void updateEvent(Event event) {
           eventRepository.save(event);
       }

       @Override
       public List<Registration> getRegistrationsByEvent(Long eventId) {
           return registrationRepository.findByEventId(eventId);
       }
       
       @Override
       public List<Event> searchEvents(String title, String category, LocalDate date) {

           if (title != null && !title.isEmpty()) {
               return eventRepository
                       .findByStatusAndTitleContainingIgnoreCase(EventStatus.APPROVED, title);
           }

           if (category != null && !category.isEmpty()) {
               return eventRepository
                       .findByStatusAndCategory(EventStatus.APPROVED, category);
           }

           if (date != null) {
               return eventRepository
                       .findByStatusAndDate(EventStatus.APPROVED, date);
           }

           return eventRepository.findByStatus(EventStatus.APPROVED);
       }
       @Override
       public List<Event> getUpcomingEvents() {
           return eventRepository.findByStatusAndDateGreaterThanEqual(
                   EventStatus.APPROVED,
                   LocalDate.now()
           );
       }
       }
