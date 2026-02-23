package com.example.Event.Management.System.service.impl;

import com.example.Event.Management.System.dto.ReservationResponse;
import com.example.Event.Management.System.dto.SeatDto;
import com.example.Event.Management.System.dto.SeatReservationRequest;
import com.example.Event.Management.System.entity.Event;
import com.example.Event.Management.System.entity.Reservation;
import com.example.Event.Management.System.entity.Seat;
import com.example.Event.Management.System.entity.User;
import com.example.Event.Management.System.enums.SeatStatus;
import com.example.Event.Management.System.exception.ResourceNotFoundException;
import com.example.Event.Management.System.exception.SeatAlreadyReservedException;
import com.example.Event.Management.System.repository.EventRepository;
import com.example.Event.Management.System.repository.ReservationRepository;
import com.example.Event.Management.System.repository.SeatRepository;
import com.example.Event.Management.System.repository.UserRepository;
import com.example.Event.Management.System.service.ReservationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationServiceImpl implements ReservationService {

    private final EventRepository eventRepository;
    private final SeatRepository seatRepository;
    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;

    public ReservationServiceImpl(EventRepository eventRepository,
                                  SeatRepository seatRepository,
                                  ReservationRepository reservationRepository,
                                  UserRepository userRepository) {
        this.eventRepository = eventRepository;
        this.seatRepository = seatRepository;
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SeatDto> getSeatsForEvent(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id " + eventId));

        return seatRepository.findByEventId(event.getId()).stream()
                .map(this::toSeatDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ReservationResponse reserveSeat(Long eventId, SeatReservationRequest request, String userEmail) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id " + eventId));

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Seat seat = seatRepository.findSeatForUpdate(event.getId(), request.getRowLabel(), request.getSeatNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Seat not found for given row and number"));

        if (seat.getStatus() == SeatStatus.RESERVED) {
            throw new SeatAlreadyReservedException("Seat is already reserved");
        }

        seat.setStatus(SeatStatus.RESERVED);
        seatRepository.save(seat);

        Reservation reservation = Reservation.builder()
                .event(event)
                .user(user)
                .seat(seat)
                .createdAt(LocalDateTime.now())
                .build();

        Reservation saved = reservationRepository.save(reservation);

        return toReservationResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponse> getReservationsForCurrentUser(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return reservationRepository.findByUserId(user.getId()).stream()
                .map(this::toReservationResponse)
                .collect(Collectors.toList());
    }

    private SeatDto toSeatDto(Seat seat) {
        return SeatDto.builder()
                .id(seat.getId())
                .rowLabel(seat.getRowLabel())
                .seatNumber(seat.getSeatNumber())
                .status(seat.getStatus())
                .build();
    }

    private ReservationResponse toReservationResponse(Reservation reservation) {
        return ReservationResponse.builder()
                .reservationId(reservation.getId())
                .eventId(reservation.getEvent().getId())
                .eventTitle(reservation.getEvent().getTitle())
                .rowLabel(reservation.getSeat().getRowLabel())
                .seatNumber(reservation.getSeat().getSeatNumber())
                .createdAt(reservation.getCreatedAt())
                .build();
    }
}

