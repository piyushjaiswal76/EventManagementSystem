package com.example.Event.Management.System.dto;

import com.example.Event.Management.System.enums.SeatStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class SeatDto {

    private Long id;
    private String rowLabel;
    private Integer seatNumber;
    private SeatStatus status;
}

