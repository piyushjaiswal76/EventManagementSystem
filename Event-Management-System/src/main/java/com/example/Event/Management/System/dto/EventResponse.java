package com.example.Event.Management.System.dto;

import com.example.Event.Management.System.enums.EventCategory;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class EventResponse {

    private Long id;
    private String title;
    private String location;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private EventCategory category;
    private Integer capacity;
    private Long organizerId;
    private String organizerName;
    private String googleCalendarLink;
}

