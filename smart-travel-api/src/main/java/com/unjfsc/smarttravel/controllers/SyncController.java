package com.unjfsc.smarttravel.controllers;

import com.unjfsc.smarttravel.dto.SyncCatalogoResponseDTO;
import com.unjfsc.smarttravel.dto.SyncViajesRequestDTO;
import com.unjfsc.smarttravel.dto.SyncViajesResponseDTO;
import com.unjfsc.smarttravel.services.SyncService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class SyncController {

    private final SyncService syncService;

    public SyncController(SyncService syncService) {
        this.syncService = syncService;
    }

    @Operation(summary = "Descarga catálogos actualizados (Hoteles, Sucursales y Vuelos)")
    @GetMapping("/sincronizacion")
    public ResponseEntity<SyncCatalogoResponseDTO> obtenerCatalogos() {
        return ResponseEntity.ok(syncService.obtenerCatalogos());
    }

    @Operation(summary = "Recibe en lote Turistas, Estancias, ViajesContratados y VuelosTurista creados offline")
    @PostMapping("/sync-viajes")
    public ResponseEntity<SyncViajesResponseDTO> sincronizarViajes(@RequestBody SyncViajesRequestDTO request) {
        try {
            return ResponseEntity.ok(syncService.sincronizarViajes(request));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new SyncViajesResponseDTO(false, e.getMessage(), 0));
        }
    }
}
