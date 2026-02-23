package com.example.Event.Management.System.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class ReservationResponse {

    private Long reservationId;
    private Long eventId;
    private String eventTitle;
    private String rowLabel;
    private Integer seatNumber;
    private LocalDateTime createdAt;
}

