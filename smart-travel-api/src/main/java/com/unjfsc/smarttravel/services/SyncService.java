package com.unjfsc.smarttravel.services;

import com.unjfsc.smarttravel.dto.SyncCatalogoResponseDTO;
import com.unjfsc.smarttravel.dto.SyncViajesRequestDTO;
import com.unjfsc.smarttravel.dto.SyncViajesResponseDTO;

public interface SyncService {

    SyncCatalogoResponseDTO obtenerCatalogos();

    SyncViajesResponseDTO sincronizarViajes(SyncViajesRequestDTO request);
}
