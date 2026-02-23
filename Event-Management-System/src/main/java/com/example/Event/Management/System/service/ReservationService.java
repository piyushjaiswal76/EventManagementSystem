package com.example.Event.Management.System.service;

import com.example.Event.Management.System.dto.ReservationResponse;
import com.example.Event.Management.System.dto.SeatDto;
import com.example.Event.Management.System.dto.SeatReservationRequest;

import java.util.List;

public interface ReservationService {

    List<SeatDto> getSeatsForEvent(Long eventId);

    ReservationResponse reserveSeat(Long eventId, SeatReservationRequest request, String userEmail);

    List<ReservationResponse> getReservationsForCurrentUser(String userEmail);
}

