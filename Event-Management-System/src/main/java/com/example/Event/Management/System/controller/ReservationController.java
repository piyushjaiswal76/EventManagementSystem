package com.example.Event.Management.System.controller;

import com.example.Event.Management.System.dto.ReservationResponse;
import com.example.Event.Management.System.dto.SeatDto;
import com.example.Event.Management.System.dto.SeatReservationRequest;
import com.example.Event.Management.System.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/events/{eventId}/seats")
    public ResponseEntity<List<SeatDto>> getSeatsForEvent(@PathVariable Long eventId) {
        return ResponseEntity.ok(reservationService.getSeatsForEvent(eventId));
    }

    @PostMapping("/events/{eventId}")
    public ResponseEntity<ReservationResponse> reserveSeat(@PathVariable Long eventId,
                                                           @Valid @RequestBody SeatReservationRequest request,
                                                           @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(reservationService.reserveSeat(eventId, request, userDetails.getUsername()));
    }

    @GetMapping("/me")
    public ResponseEntity<List<ReservationResponse>> getMyReservations(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(reservationService.getReservationsForCurrentUser(userDetails.getUsername()));
    }
}

