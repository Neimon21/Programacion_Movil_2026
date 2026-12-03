package com.unjfsc.smarttravel.services;

import com.unjfsc.smarttravel.dto.*;
import com.unjfsc.smarttravel.entities.*;
import com.unjfsc.smarttravel.repositories.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SyncServiceImpl implements SyncService {

    private final HotelRepository hotelRepository;
    private final SucursalRepository sucursalRepository;
    private final VueloRepository vueloRepository;
    private final TuristaRepository turistaRepository;
    private final EstanciaRepository estanciaRepository;
    private final ViajeContratadoRepository viajeRepository;
    private final VueloTuristaRepository vueloTuristaRepository;

    public SyncServiceImpl(HotelRepository hotelRepository,
                           SucursalRepository sucursalRepository,
                           VueloRepository vueloRepository,
                           TuristaRepository turistaRepository,
                           EstanciaRepository estanciaRepository,
                           ViajeContratadoRepository viajeRepository,
                           VueloTuristaRepository vueloTuristaRepository) {
        this.hotelRepository = hotelRepository;
        this.sucursalRepository = sucursalRepository;
        this.vueloRepository = vueloRepository;
        this.turistaRepository = turistaRepository;
        this.estanciaRepository = estanciaRepository;
        this.viajeRepository = viajeRepository;
        this.vueloTuristaRepository = vueloTuristaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public SyncCatalogoResponseDTO obtenerCatalogos() {
        List<HotelDTO> hoteles = hotelRepository.findAll().stream()
                .map(HotelDTO::fromEntity)
                .toList();
        List<SucursalDTO> sucursales = sucursalRepository.findAll().stream()
                .map(SucursalDTO::fromEntity)
                .toList();
        List<VueloDTO> vuelos = vueloRepository.findAll().stream()
                .map(VueloDTO::fromEntity)
                .toList();
        return new SyncCatalogoResponseDTO(hoteles, sucursales, vuelos);
    }

    @Override
    @Transactional
    public SyncViajesResponseDTO sincronizarViajes(SyncViajesRequestDTO request) {
        if (request == null) {
            throw new IllegalArgumentException("El lote de sincronización no puede ser nulo.");
        }

        LocalDateTime ahora = LocalDateTime.now();
        int totalSincronizados = 0;

        Map<Integer, Integer> mapaTuristas = new HashMap<>();
        Map<Integer, Integer> mapaEstancias = new HashMap<>();
        Map<Integer, Integer> mapaViajes = new HashMap<>();

        // 1. Turistas pendientes
        if (request.getTuristas() != null) {
            for (TuristaDTO dto : request.getTuristas()) {
                if (dto.getNombreTurista() == null || dto.getNombreTurista().trim().isEmpty()
                        || dto.getApellidosTurista() == null || dto.getApellidosTurista().trim().isEmpty()) {
                    throw new IllegalArgumentException("Nombre y apellidos del turista son obligatorios.");
                }
                Turista entity = new Turista();
                entity.setNombreTurista(dto.getNombreTurista().trim());
                entity.setApellidosTurista(dto.getApellidosTurista().trim());
                entity.setDireccionTurista(dto.getDireccionTurista() != null ? dto.getDireccionTurista().trim() : null);
                entity.setTelefonoTurista(dto.getTelefonoTurista() != null ? dto.getTelefonoTurista().trim() : null);
                entity.setEstadoSync(1);
                entity.setUltimaActualizacion(ahora);

                Turista guardado = turistaRepository.save(entity);
                if (dto.getCodigoTuristas() != null) {
                    mapaTuristas.put(dto.getCodigoTuristas(), guardado.getCodigoTuristas());
                }
                totalSincronizados++;
            }
        }

        // 2. Estancias pendientes (Validación de negocio remota: FechaSalida > FechaEntrada)
        if (request.getEstancias() != null) {
            for (EstanciaDTO dto : request.getEstancias()) {
                LocalDate entrada = parseFecha(dto.getFechaEntrada(), "FechaEntrada");
                LocalDate salida = parseFecha(dto.getFechaSalida(), "FechaSalida");
                if (!salida.isAfter(entrada)) {
                    throw new IllegalArgumentException(
                            "Validación remota: FechaSalida (" + salida + ") debe ser posterior a FechaEntrada (" + entrada + ").");
                }
                if (dto.getHotelesCodigoHotel() == null || !hotelRepository.existsById(dto.getHotelesCodigoHotel())) {
                    throw new IllegalArgumentException("El hotel #" + dto.getHotelesCodigoHotel() + " no existe en el servidor.");
                }

                Estancia entity = new Estancia();
                entity.setPension(dto.getPension() != null ? dto.getPension().trim() : "Solo alojamiento");
                entity.setFechaEntrada(entrada);
                entity.setFechaSalida(salida);
                entity.setHotelesCodigoHotel(dto.getHotelesCodigoHotel());
                entity.setEstadoSync(1);
                entity.setUltimaActualizacion(ahora);

                Estancia guardada = estanciaRepository.save(entity);
                if (dto.getCodigoEstancia() != null) {
                    mapaEstancias.put(dto.getCodigoEstancia(), guardada.getCodigoEstancia());
                }
                totalSincronizados++;
            }
        }

        // 3. ViajesContratados pendientes (solo rutas multimedia, sin BLOB)
        if (request.getViajesContratados() != null) {
            for (ViajeContratadoDTO dto : request.getViajesContratados()) {
                Integer turistaId = resolverId(mapaTuristas, dto.getTuristasCodigoTuristas());
                Integer estanciaId = resolverId(mapaEstancias, dto.getEstanciasCodigoEstancia());
                Integer sucursalId = dto.getSucursalesCodigoSucursal();

                if (turistaId == null || !turistaRepository.existsById(turistaId)) {
                    throw new IllegalArgumentException("Turista #" + dto.getTuristasCodigoTuristas() + " no encontrado para el viaje.");
                }
                if (sucursalId == null || !sucursalRepository.existsById(sucursalId)) {
                    throw new IllegalArgumentException("Sucursal #" + sucursalId + " no encontrada para el viaje.");
                }
                if (estanciaId == null || !estanciaRepository.existsById(estanciaId)) {
                    throw new IllegalArgumentException("Estancia #" + dto.getEstanciasCodigoEstancia() + " no encontrada para el viaje.");
                }

                ViajeContratado entity = new ViajeContratado();
                entity.setTuristasCodigoTuristas(turistaId);
                entity.setSucursalesCodigoSucursal(sucursalId);
                entity.setEstanciasCodigoEstancia(estanciaId);
                entity.setRutaFoto(dto.getRutaFoto());
                entity.setRutaAudio(dto.getRutaAudio());
                entity.setRutaVideo(dto.getRutaVideo());
                entity.setEstadoSync(1);
                entity.setUltimaActualizacion(ahora);

                ViajeContratado guardado = viajeRepository.save(entity);
                if (dto.getCodigoViaje() != null) {
                    mapaViajes.put(dto.getCodigoViaje(), guardado.getCodigoViaje());
                }
                totalSincronizados++;
            }
        }

        // 4. VuelosTurista pendientes (Validación remota de límites PlazasTotales y PlazasTurista)
        if (request.getVuelosTurista() != null) {
            for (VueloTuristaDTO dto : request.getVuelosTurista()) {
                Integer viajeId = resolverId(mapaViajes, dto.getViajesContratadosCodigoViaje());
                Integer numVuelo = dto.getVuelosNumeroVuelo();

                if (viajeId == null || !viajeRepository.existsById(viajeId)) {
                    throw new IllegalArgumentException("Viaje #" + dto.getViajesContratadosCodigoViaje() + " no encontrado para la reserva de vuelo.");
                }
                Vuelo vuelo = numVuelo != null ? vueloRepository.findById(numVuelo).orElse(null) : null;
                if (vuelo == null) {
                    throw new IllegalArgumentException("Vuelo #" + numVuelo + " no existe en el servidor.");
                }

                String clase = dto.getClase() != null ? dto.getClase().trim() : "Turista";
                long reservadasTotales = vueloTuristaRepository.countByVuelosNumeroVuelo(numVuelo);
                long reservadasTurista = vueloTuristaRepository.countByVuelosNumeroVueloAndClaseIgnoreCase(numVuelo, "Turista");

                if (reservadasTotales >= vuelo.getPlazasTotales()) {
                    throw new IllegalArgumentException("Validación remota: el vuelo #" + numVuelo + " excede el límite de PlazasTotales.");
                }
                if ("Turista".equalsIgnoreCase(clase) && reservadasTurista >= vuelo.getPlazasTurista()) {
                    throw new IllegalArgumentException("Validación remota: el vuelo #" + numVuelo + " excede el límite de PlazasTurista.");
                }
                if ("Ejecutiva".equalsIgnoreCase(clase)) {
                    long plazasEjecutivas = vuelo.getPlazasTotales() - vuelo.getPlazasTurista();
                    long reservadasEjecutivas = reservadasTotales - reservadasTurista;
                    if (reservadasEjecutivas >= plazasEjecutivas) {
                        throw new IllegalArgumentException("Validación remota: el vuelo #" + numVuelo + " no tiene plazas Ejecutivas disponibles.");
                    }
                }

                VueloTurista entity = new VueloTurista();
                entity.setClase("Turista".equalsIgnoreCase(clase) ? "Turista" : "Ejecutiva");
                entity.setVuelosNumeroVuelo(numVuelo);
                entity.setViajesContratadosCodigoViaje(viajeId);
                entity.setEstadoSync(1);
                entity.setUltimaActualizacion(ahora);

                vueloTuristaRepository.save(entity);
                totalSincronizados++;
            }
        }

        String msg = totalSincronizados == 0
                ? "No había registros pendientes para sincronizar."
                : "Sincronización exitosa: " + totalSincronizados + " registro(s) guardados en el servidor.";

        return new SyncViajesResponseDTO(true, msg, totalSincronizados);
    }

    private Integer resolverId(Map<Integer, Integer> mapa, Integer idLocal) {
        if (idLocal == null) {
            return null;
        }
        return mapa.getOrDefault(idLocal, idLocal);
    }

    private LocalDate parseFecha(String fecha, String campo) {
        if (fecha == null || fecha.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
        }
        try {
            return LocalDate.parse(fecha.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Formato inválido en " + campo + " (se espera yyyy-MM-dd): " + fecha);
        }
    }
}
