package com.unjfsc.smarttravel.security;

import com.unjfsc.smarttravel.entities.Usuario;

public interface JwtService {

    String generateToken(Usuario usuario);

    String extractUsername(String token);

    String getRoleFromToken(String token);

    boolean isTokenValid(String token);
}
