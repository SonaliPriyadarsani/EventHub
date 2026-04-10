package com.eventmanagement.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.eventmanagement.dto.EventReportDTO;
import com.eventmanagement.model.Event;
import com.eventmanagement.repository.EventRepository;
import com.eventmanagement.repository.FeedbackRepository;
import com.eventmanagement.repository.RegistrationRepository;
import com.eventmanagement.repository.UserRepository;

import jakarta.servlet.http.HttpServletResponse;

@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private RegistrationRepository registrationRepository;
    
    @Autowired
    private FeedbackRepository feedbackRepository;

    @Override
    public long getTotalUsers() {
        return userRepository.count();
    }

    @Override
    public long getTotalEvents() {
        return eventRepository.count();
    }
    @Override
    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    @Override
    public long getTotalRegistrations() {
        return registrationRepository.count();
    }

    @Override
    public Map<String, Long> getRegistrationsPerEvent() {

        Map<String, Long> report = new HashMap<>();
        List<Event> events = eventRepository.findAll();

        for (Event event : events) {
            long count = registrationRepository.findAll()
                    .stream()
                    .filter(r -> r.getEvent().getId()
                            .equals(event.getId()))
                    .count();

            report.put(event.getTitle(), count);
        }
        return report;
    }
    
    @Override
    public void generateEventReport(Long eventId, HttpServletResponse response) {

        try {
            Event event = eventRepository.findById(eventId).orElseThrow();

            long totalRegs = registrationRepository.countByEvent(event);

            Double avgRating = feedbackRepository.getAverageRatingByEvent(event);
            if (avgRating == null) avgRating = 0.0;

            List<String> feedbackList = feedbackRepository.findByEvent(event)
                    .stream()
                    .map(f -> f.getUser().getEmail() + " : " + f.getComments()
                            + " (Rating: " + f.getRating() + ")")
                    .toList();

            // ✅ DTO creation
            EventReportDTO dto = new EventReportDTO();
            dto.setEventTitle(event.getTitle());
            dto.setEventDate(event.getDate());
            dto.setTotalRegistrations(totalRegs);
            dto.setAverageRating(avgRating);
            dto.setFeedbacks(feedbackList);

            // ✅ Generate PDF
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=event_report.pdf");

            com.itextpdf.kernel.pdf.PdfWriter writer =
                    new com.itextpdf.kernel.pdf.PdfWriter(response.getOutputStream());

            com.itextpdf.kernel.pdf.PdfDocument pdf =
                    new com.itextpdf.kernel.pdf.PdfDocument(writer);

            com.itextpdf.layout.Document document =
                    new com.itextpdf.layout.Document(pdf);

            document.add(new com.itextpdf.layout.element.Paragraph("Event Report"));
            document.add(new com.itextpdf.layout.element.Paragraph("Event: " + dto.getEventTitle()));
            document.add(new com.itextpdf.layout.element.Paragraph("Date: " + dto.getEventDate()));
            document.add(new com.itextpdf.layout.element.Paragraph("Total Registrations: " + dto.getTotalRegistrations()));
            document.add(new com.itextpdf.layout.element.Paragraph("Average Rating: " + dto.getAverageRating()));

            document.add(new com.itextpdf.layout.element.Paragraph("\nFeedback:\n"));

            for (String fb : dto.getFeedbacks()) {
                document.add(new com.itextpdf.layout.element.Paragraph(fb));
            }

            document.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
