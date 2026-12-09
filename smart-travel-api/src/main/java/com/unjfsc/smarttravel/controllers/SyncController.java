package com.unjfsc.smarttravel.controllers;

import com.unjfsc.smarttravel.dto.SyncCatalogoResponseDTO;
import com.unjfsc.smarttravel.dto.SyncViajesRequestDTO;
import com.unjfsc.smarttravel.dto.SyncViajesResponseDTO;
import com.unjfsc.smarttravel.services.SyncService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class SyncController {

    private final SyncService syncService;

    public SyncController(SyncService syncService) {
        this.syncService = syncService;
    }

    @Operation(summary = "Descargar catálogos actualizados")
    @GetMapping("/sincronizacion")
    public ResponseEntity<SyncCatalogoResponseDTO> obtenerCatalogos() {
        return ResponseEntity.ok(syncService.obtenerCatalogos());
    }

    @Operation(summary = "Sincronizar registros offline mediante equivalencias")
    @PostMapping("/sync-viajes")
    public ResponseEntity<SyncViajesResponseDTO> sincronizarViajes(@RequestBody SyncViajesRequestDTO request) {
        try {
            return ResponseEntity.ok(syncService.sincronizarViajes(request));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new SyncViajesResponseDTO(false, e.getMessage(), 0));
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new SyncViajesResponseDTO(false, e.getMessage(), 0));
        } catch (PessimisticLockingFailureException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new SyncViajesResponseDTO(false, "Existe otra operación en curso. Vuelva a sincronizar.", 0));
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new SyncViajesResponseDTO(false, "Conflicto de integridad durante la sincronización.", 0));
        }
    }
}