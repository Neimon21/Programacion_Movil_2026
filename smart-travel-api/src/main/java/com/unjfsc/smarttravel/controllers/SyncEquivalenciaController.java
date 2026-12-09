package com.unjfsc.smarttravel.controllers;

import com.unjfsc.smarttravel.dto.SyncConfirmacionDTO;
import com.unjfsc.smarttravel.entities.Usuario;
import com.unjfsc.smarttravel.entities.ViajeContratado;
import com.unjfsc.smarttravel.repositories.UsuarioRepository;
import com.unjfsc.smarttravel.repositories.ViajeContratadoRepository;
import com.unjfsc.smarttravel.services.SyncRegistroService;
import com.unjfsc.smarttravel.util.SyncIdentity;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Objects;

@RestController
@RequestMapping("/api/sync-viajes")
public class SyncEquivalenciaController {

    private final SyncRegistroService syncRegistroService;
    private final UsuarioRepository usuarioRepository;
    private final ViajeContratadoRepository viajeRepository;

    public SyncEquivalenciaController(SyncRegistroService syncRegistroService,
            UsuarioRepository usuarioRepository, ViajeContratadoRepository viajeRepository) {
        this.syncRegistroService = syncRegistroService;
        this.usuarioRepository = usuarioRepository;
        this.viajeRepository = viajeRepository;
    }

    @GetMapping("/equivalencia/{idLocal}")
    public SyncConfirmacionDTO obtenerEquivalencia(
            @PathVariable("idLocal") Integer idLocal,
            @RequestParam("dispositivo_id") String dispositivoId,
            Authentication auth) {

        if (auth == null || !auth.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        Usuario usuario = usuarioRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
        if (!"ADMIN".equalsIgnoreCase(usuario.getRol())
                && !"AGENTE".equalsIgnoreCase(usuario.getRol())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        String dispositivo;
        try {
            dispositivo = SyncIdentity.validarUuid(dispositivoId, "dispositivo_id");
            if (idLocal == null || idLocal <= 0) {
                throw new IllegalArgumentException("Código local inválido");
            }
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }

        Integer idRemoto = syncRegistroService.obtenerIdRemoto(
                usuario.getUsername(), dispositivo, SyncRegistroService.VIAJE, idLocal)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "El viaje todavía no tiene equivalencia remota"));
        ViajeContratado viaje = viajeRepository.findById(idRemoto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if ("AGENTE".equalsIgnoreCase(usuario.getRol())
                && (usuario.getCodigoSucursal() == null || !Objects.equals(
                        usuario.getCodigoSucursal(), viaje.getSucursalesCodigoSucursal()))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return new SyncConfirmacionDTO(SyncRegistroService.VIAJE, idLocal, idRemoto);
    }
}
