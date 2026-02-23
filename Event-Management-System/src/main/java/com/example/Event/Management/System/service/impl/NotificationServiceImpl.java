package com.example.Event.Management.System.service.impl;

import com.example.Event.Management.System.dto.NotificationDto;
import com.example.Event.Management.System.dto.NotificationRequest;
import com.example.Event.Management.System.entity.Event;
import com.example.Event.Management.System.entity.Notification;
import com.example.Event.Management.System.exception.ResourceNotFoundException;
import com.example.Event.Management.System.repository.EventRepository;
import com.example.Event.Management.System.repository.NotificationRepository;
import com.example.Event.Management.System.service.NotificationService;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final EventRepository eventRepository;
    private final NotificationRepository notificationRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public NotificationServiceImpl(EventRepository eventRepository,
                                   NotificationRepository notificationRepository,
                                   SimpMessagingTemplate messagingTemplate) {
        this.eventRepository = eventRepository;
        this.notificationRepository = notificationRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    @Transactional
    public NotificationDto createNotification(Long eventId, NotificationRequest request) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id " + eventId));

        Notification notification = Notification.builder()
                .event(event)
                .type(request.getType())
                .message(request.getMessage())
                .createdAt(LocalDateTime.now())
                .build();

        Notification saved = notificationRepository.save(notification);
        NotificationDto dto = toDto(saved);

        // Push over WebSocket to all subscribed clients
        messagingTemplate.convertAndSend("/topic/events/" + eventId, dto);

        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationDto> getNotificationsForEvent(Long eventId) {
        eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id " + eventId));

        return notificationRepository.findByEventId(eventId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private NotificationDto toDto(Notification notification) {
        return NotificationDto.builder()
                .id(notification.getId())
                .eventId(notification.getEvent().getId())
                .type(notification.getType())
                .message(notification.getMessage())
                .createdAt(notification.getCreatedAt())
                .build();
    }
}

