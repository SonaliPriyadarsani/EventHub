package com.eventmanagement.service;

import java.util.List;

import com.eventmanagement.model.Event;

import jakarta.servlet.http.HttpServletResponse;

public interface ReportService {

    long getTotalUsers();

    long getTotalEvents();

    long getTotalRegistrations();

    List<Event> getAllEvents();
    void generateEventReport(Long eventId, HttpServletResponse response);

}
