package com.unjfsc.smarttravel.services;

import com.unjfsc.smarttravel.entities.SyncRegistro;
import com.unjfsc.smarttravel.repositories.SyncRegistroRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class SyncRegistroService {

    public static final String TURISTA = "TURISTA";
    public static final String ESTANCIA = "ESTANCIA";
    public static final String VIAJE = "VIAJE";
    public static final String RESERVA = "RESERVA";

    private static final Set<String> TIPOS_VALIDOS = Set.of(TURISTA, ESTANCIA, VIAJE, RESERVA);

    private final SyncRegistroRepository syncRegistroRepository;

    public SyncRegistroService(
            SyncRegistroRepository syncRegistroRepository) {

        this.syncRegistroRepository = syncRegistroRepository;
    }

    public Optional<SyncRegistro> buscarEquivalencia(String usuario, String dispositivoId,
            String tipoEntidad, Integer idLocal) {

        validarIdentidad(usuario, dispositivoId, tipoEntidad, idLocal);

        return syncRegistroRepository.findByUsuarioAndDispositivoIdAndTipoEntidadAndIdLocal(
                usuario, dispositivoId, tipoEntidad, idLocal);
    }

    public Optional<Integer> obtenerIdRemoto(String usuario, String dispositivoId,
            String tipoEntidad, Integer idLocal) {

        return buscarEquivalencia(usuario, dispositivoId, tipoEntidad, idLocal).map(SyncRegistro::getIdRemoto);
    }

    public Integer resolverIdRemoto(String usuario, String dispositivoId, String tipoEntidad, Integer idLocal) {

        return obtenerIdRemoto(usuario, dispositivoId, tipoEntidad, idLocal).orElseThrow(() ->
                new IllegalArgumentException(
                        "No existe equivalencia para "
                                + tipoEntidad
                                + " con código local #"
                                + idLocal
                )
        );
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public SyncRegistro registrarEquivalencia(String usuario, String dispositivoId,
            String tipoEntidad, Integer idLocal, Integer idRemoto) {

        validarIdentidad(usuario, dispositivoId, tipoEntidad, idLocal);

        if (idRemoto == null || idRemoto <= 0) {

            throw new IllegalArgumentException("El identificador remoto no es válido.");
        }

        Optional<SyncRegistro> existente =
                buscarEquivalencia(usuario, dispositivoId, tipoEntidad, idLocal);

        if (existente.isPresent()) {

            SyncRegistro registro = existente.get();

            if (!registro.getIdRemoto().equals(idRemoto)) {

                throw new IllegalArgumentException(
                        "Conflicto de equivalencia para "
                                + tipoEntidad
                                + " con código local #"
                                + idLocal
                );
            }

            registro.setUltimaSincronizacion(LocalDateTime.now());

            return syncRegistroRepository.saveAndFlush(registro);
        }

        SyncRegistro registro = new SyncRegistro(usuario, dispositivoId, tipoEntidad, idLocal, idRemoto);

        return syncRegistroRepository.saveAndFlush(registro);
    }

    public List<SyncRegistro> obtenerEquivalencias(String usuario, String dispositivoId) {

        if (usuario == null || usuario.isBlank() || dispositivoId == null || dispositivoId.isBlank()) {

            throw new IllegalArgumentException("Identidad de sincronización inválida.");
        }

        return syncRegistroRepository.findByUsuarioAndDispositivoId(usuario, dispositivoId);
    }

    private void validarIdentidad(String usuario, String dispositivoId, String tipoEntidad, Integer idLocal) {

        if (usuario == null || usuario.isBlank() || usuario.length() > 100) {

            throw new IllegalArgumentException("Usuario de sincronización inválido.");
        }

        if (dispositivoId == null || dispositivoId.isBlank()) {

            throw new IllegalArgumentException("El identificador del dispositivo es obligatorio.");
        }

        if (tipoEntidad == null || !TIPOS_VALIDOS.contains(tipoEntidad)) {

            throw new IllegalArgumentException("Tipo de entidad de sincronización inválido.");
        }

        if (idLocal == null || idLocal <= 0) {

            throw new IllegalArgumentException("El identificador local no es válido.");
        }
    }
}
