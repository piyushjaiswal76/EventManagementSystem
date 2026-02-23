package com.example.Event.Management.System.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SeatReservationRequest {

    @NotBlank
    private String rowLabel;

    @NotNull
    private Integer seatNumber;
}

