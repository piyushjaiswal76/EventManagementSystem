package com.example.Event.Management.System.service.impl;

import com.example.Event.Management.System.dto.EventCreateRequest;
import com.example.Event.Management.System.dto.EventResponse;
import com.example.Event.Management.System.dto.EventUpdateRequest;
import com.example.Event.Management.System.entity.Event;
import com.example.Event.Management.System.entity.User;
import com.example.Event.Management.System.enums.SeatStatus;
import com.example.Event.Management.System.exception.BadRequestException;
import com.example.Event.Management.System.exception.ResourceNotFoundException;
import com.example.Event.Management.System.repository.EventRepository;
import com.example.Event.Management.System.repository.SeatRepository;
import com.example.Event.Management.System.repository.UserRepository;
import com.example.Event.Management.System.service.EventService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final SeatRepository seatRepository;

    public EventServiceImpl(EventRepository eventRepository,
                            UserRepository userRepository,
                            SeatRepository seatRepository) {
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.seatRepository = seatRepository;
    }

    @Override
    @Transactional
    public EventResponse createEvent(EventCreateRequest request, String organizerEmail) {
        User organizer = userRepository.findByEmail(organizerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Organizer not found"));

        if (request.getEndDateTime().isBefore(request.getStartDateTime())) {
            throw new BadRequestException("End date/time must be after start date/time");
        }

        Event event = Event.builder()
                .title(request.getTitle())
                .location(request.getLocation())
                .startDateTime(request.getStartDateTime())
                .endDateTime(request.getEndDateTime())
                .category(request.getCategory())
                .capacity(request.getCapacity())
                .organizer(organizer)
                .build();

        Event saved = eventRepository.save(event);

        // Initialize simple seat map: rows A.., seat numbers 1..capacity
        int seatsPerRow = 10;
        int totalRows = (int) Math.ceil(saved.getCapacity() / (double) seatsPerRow);
        for (int rowIndex = 0; rowIndex < totalRows; rowIndex++) {
            char rowChar = (char) ('A' + rowIndex);
            for (int seatNum = 1; seatNum <= seatsPerRow; seatNum++) {
                int globalSeatNumber = rowIndex * seatsPerRow + seatNum;
                if (globalSeatNumber > saved.getCapacity()) {
                    break;
                }
                com.example.Event.Management.System.entity.Seat seat =
                        com.example.Event.Management.System.entity.Seat.builder()
                                .event(saved)
                                .rowLabel(String.valueOf(rowChar))
                                .seatNumber(seatNum)
                                .status(SeatStatus.AVAILABLE)
                                .build();
                seatRepository.save(seat);
            }
        }

        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventResponse> getAllEvents() {
        return eventRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public EventResponse getEventById(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id " + id));
        return toResponse(event);
    }

    @Override
    @Transactional
    public EventResponse updateEvent(Long id, EventUpdateRequest request, String organizerEmail) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id " + id));

        if (!event.getOrganizer().getEmail().equals(organizerEmail)) {
            throw new BadRequestException("You are not the organizer of this event");
        }

        if (request.getEndDateTime().isBefore(request.getStartDateTime())) {
            throw new BadRequestException("End date/time must be after start date/time");
        }

        event.setTitle(request.getTitle());
        event.setLocation(request.getLocation());
        event.setStartDateTime(request.getStartDateTime());
        event.setEndDateTime(request.getEndDateTime());
        event.setCategory(request.getCategory());
        event.setCapacity(request.getCapacity());

        Event saved = eventRepository.save(event);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteEvent(Long id, String organizerEmail) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id " + id));

        if (!event.getOrganizer().getEmail().equals(organizerEmail)) {
            throw new BadRequestException("You are not the organizer of this event");
        }

        eventRepository.delete(event);
    }

    @Override
    @Transactional(readOnly = true)
    public String getGoogleCalendarLink(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id " + eventId));

        return buildGoogleCalendarLink(event);
    }

    private EventResponse toResponse(Event event) {
        return EventResponse.builder()
                .id(event.getId())
                .title(event.getTitle())
                .location(event.getLocation())
                .startDateTime(event.getStartDateTime())
                .endDateTime(event.getEndDateTime())
                .category(event.getCategory())
                .capacity(event.getCapacity())
                .organizerId(event.getOrganizer() != null ? event.getOrganizer().getId() : null)
                .organizerName(event.getOrganizer() != null ? event.getOrganizer().getFullName() : null)
                .googleCalendarLink(buildGoogleCalendarLink(event))
                .build();
    }

    private String buildGoogleCalendarLink(Event event) {
        ZonedDateTime startUtc = event.getStartDateTime()
                .atZone(ZoneId.systemDefault())
                .withZoneSameInstant(ZoneId.of("UTC"));
        ZonedDateTime endUtc = event.getEndDateTime()
                .atZone(ZoneId.systemDefault())
                .withZoneSameInstant(ZoneId.of("UTC"));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'");

        String dates = startUtc.format(formatter) + "/" + endUtc.format(formatter);

        String title = urlEncode(event.getTitle());
        String location = urlEncode(event.getLocation());
        String details = urlEncode("Event from Event Management System");

        return "https://calendar.google.com/calendar/render?action=TEMPLATE"
                + "&text=" + title
                + "&details=" + details
                + "&location=" + location
                + "&dates=" + dates;
    }

    private String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}

