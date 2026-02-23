package com.example.Event.Management.System.service;

import com.example.Event.Management.System.dto.AuthRequest;
import com.example.Event.Management.System.dto.AuthResponse;
import com.example.Event.Management.System.dto.RegisterRequest;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(AuthRequest request);
}

