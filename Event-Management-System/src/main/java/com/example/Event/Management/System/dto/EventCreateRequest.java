package com.example.Event.Management.System.dto;

import com.example.Event.Management.System.enums.EventCategory;
import com.example.Event.Management.System.validation.RegexPatterns;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class EventCreateRequest {

    @NotNull
    @Pattern(regexp = RegexPatterns.TITLE, message = "Title has invalid format")
    private String title;

    @NotNull
    @Pattern(regexp = RegexPatterns.LOCATION, message = "Location has invalid format")
    private String location;

    @NotNull
    @Future
    private LocalDateTime startDateTime;

    @NotNull
    @Future
    private LocalDateTime endDateTime;

    @NotNull
    private EventCategory category;

    @NotNull
    @Min(1)
    private Integer capacity;
}

