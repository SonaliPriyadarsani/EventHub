package com.eventmanagement.dto;

import java.time.LocalDate;
import java.util.List;

public class EventReportDTO {

    private String eventTitle;
    private LocalDate eventDate;
    private long totalRegistrations;
    private double averageRating;
    private List<String> feedbacks;

    // Getters & Setters
    public String getEventTitle() { return eventTitle; }
    public void setEventTitle(String eventTitle) { this.eventTitle = eventTitle; }

    public LocalDate getEventDate() { return eventDate; }
    public void setEventDate(LocalDate eventDate) { this.eventDate = eventDate; }

    public long getTotalRegistrations() { return totalRegistrations; }
    public void setTotalRegistrations(long totalRegistrations) { this.totalRegistrations = totalRegistrations; }

    public double getAverageRating() { return averageRating; }
    public void setAverageRating(double averageRating) { this.averageRating = averageRating; }

    public List<String> getFeedbacks() { return feedbacks; }
    public void setFeedbacks(List<String> feedbacks) { this.feedbacks = feedbacks; }
}