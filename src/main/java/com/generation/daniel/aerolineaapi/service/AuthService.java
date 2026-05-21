package com.generation.daniel.aerolineaapi.service;

import com.generation.daniel.aerolineaapi.dto.request.LoginRequest;
import com.generation.daniel.aerolineaapi.dto.request.RefreshRequest;
import com.generation.daniel.aerolineaapi.dto.request.RegisterRequest;
import com.generation.daniel.aerolineaapi.dto.response.AuthResponse;
import com.generation.daniel.aerolineaapi.dto.response.ClienteResponse;

public interface AuthService {
    AuthResponse login(LoginRequest request);
    ClienteResponse register(RegisterRequest request);
    AuthResponse refresh(RefreshRequest request);
}
