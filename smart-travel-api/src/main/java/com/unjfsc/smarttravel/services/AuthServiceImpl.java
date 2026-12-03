package com.unjfsc.smarttravel.services;

import com.unjfsc.smarttravel.dto.LoginRequestDTO;
import com.unjfsc.smarttravel.dto.LoginResponseDTO;
import com.unjfsc.smarttravel.dto.UsuarioDTO;
import com.unjfsc.smarttravel.entities.Usuario;
import com.unjfsc.smarttravel.repositories.UsuarioRepository;
import com.unjfsc.smarttravel.security.HashUtil;
import com.unjfsc.smarttravel.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;

    public AuthServiceImpl(UsuarioRepository usuarioRepository, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.jwtService = jwtService;
    }

    @Override
    public LoginResponseDTO login(LoginRequestDTO request) {
        if (request == null || request.getUsername() == null || request.getPassword() == null
                || request.getUsername().trim().isEmpty() || request.getPassword().trim().isEmpty()) {
            throw new BadCredentialsException("Usuario y contraseña requeridos");
        }

        Usuario usuario = usuarioRepository.findByUsername(request.getUsername().trim())
                .orElseThrow(() -> new BadCredentialsException("Credenciales incorrectas"));

        String hashIngresado = HashUtil.sha256(request.getPassword().trim());
        if (!hashIngresado.equalsIgnoreCase(usuario.getPasswordHash())) {
            throw new BadCredentialsException("Credenciales incorrectas");
        }

        String token = jwtService.generateToken(usuario);
        return new LoginResponseDTO(token, "Inicio de sesión exitoso", UsuarioDTO.fromEntity(usuario));
    }
}
