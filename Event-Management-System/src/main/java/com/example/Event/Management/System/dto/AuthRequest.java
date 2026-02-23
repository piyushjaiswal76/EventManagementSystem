package com.example.Event.Management.System.dto;

import com.example.Event.Management.System.validation.RegexPatterns;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthRequest {

    @NotBlank
    @Pattern(regexp = RegexPatterns.EMAIL, message = "Invalid email format")
    private String email;

    @NotBlank
    private String password;
}

