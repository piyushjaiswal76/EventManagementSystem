package com.example.Event.Management.System.dto;

import com.example.Event.Management.System.enums.NotificationType;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class NotificationDto {

    private Long id;
    private Long eventId;
    private NotificationType type;
    private String message;
    private LocalDateTime createdAt;
}

