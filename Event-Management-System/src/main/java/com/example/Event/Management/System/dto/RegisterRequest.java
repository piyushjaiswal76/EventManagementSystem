package com.example.Event.Management.System.dto;

import com.example.Event.Management.System.validation.RegexPatterns;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {

    @NotBlank
    @Pattern(regexp = RegexPatterns.NAME, message = "Name should contain only letters and spaces")
    private String fullName;

    @NotBlank
    @Pattern(regexp = RegexPatterns.EMAIL, message = "Invalid email format")
    private String email;

    @NotBlank
    @Pattern(regexp = RegexPatterns.PASSWORD,
            message = "Password must be at least 8 characters and contain upper, lower, digit and special character")
    private String password;
}

