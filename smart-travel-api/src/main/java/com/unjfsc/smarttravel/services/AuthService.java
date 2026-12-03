package com.unjfsc.smarttravel.services;

import com.unjfsc.smarttravel.dto.LoginRequestDTO;
import com.unjfsc.smarttravel.dto.LoginResponseDTO;

public interface AuthService {

    LoginResponseDTO login(LoginRequestDTO request);
}
