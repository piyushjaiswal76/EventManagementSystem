package com.example.Event.Management.System.service;

import com.example.Event.Management.System.dto.EventCreateRequest;
import com.example.Event.Management.System.dto.EventResponse;
import com.example.Event.Management.System.dto.EventUpdateRequest;

import java.util.List;

public interface EventService {

    EventResponse createEvent(EventCreateRequest request, String organizerEmail);

    List<EventResponse> getAllEvents();

    EventResponse getEventById(Long id);

    EventResponse updateEvent(Long id, EventUpdateRequest request, String organizerEmail);

    void deleteEvent(Long id, String organizerEmail);

    String getGoogleCalendarLink(Long eventId);
}

