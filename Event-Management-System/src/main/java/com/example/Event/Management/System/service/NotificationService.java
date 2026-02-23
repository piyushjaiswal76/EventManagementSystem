package com.example.Event.Management.System.service;

import com.example.Event.Management.System.dto.NotificationDto;
import com.example.Event.Management.System.dto.NotificationRequest;

import java.util.List;

public interface NotificationService {

    NotificationDto createNotification(Long eventId, NotificationRequest request);

    List<NotificationDto> getNotificationsForEvent(Long eventId);
}

