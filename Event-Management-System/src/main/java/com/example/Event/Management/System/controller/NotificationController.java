package com.example.Event.Management.System.controller;

import com.example.Event.Management.System.dto.NotificationDto;
import com.example.Event.Management.System.dto.NotificationRequest;
import com.example.Event.Management.System.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/organizer/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PreAuthorize("hasAnyRole('ADMIN','ORGANIZER')")
    @PostMapping("/events/{eventId}")
    public ResponseEntity<NotificationDto> createNotification(@PathVariable Long eventId,
                                                              @Valid @RequestBody NotificationRequest request) {
        return ResponseEntity.ok(notificationService.createNotification(eventId, request));
    }

    @PreAuthorize("hasAnyRole('ADMIN','ORGANIZER')")
    @GetMapping("/events/{eventId}")
    public ResponseEntity<List<NotificationDto>> getNotificationsForEvent(@PathVariable Long eventId) {
        return ResponseEntity.ok(notificationService.getNotificationsForEvent(eventId));
    }
}

