package com.unjfsc.smarttravel.services;

import com.unjfsc.smarttravel.dto.*;
import com.unjfsc.smarttravel.entities.*;
import com.unjfsc.smarttravel.repositories.*;
import com.unjfsc.smarttravel.util.SyncIdentity;
import com.unjfsc.smarttravel.util.SyncValidation;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class SyncServiceImpl implements SyncService {

    private final HotelRepository hotelRepository;
    private final SucursalRepository sucursalRepository;
    private final VueloRepository vueloRepository;
    private final TuristaRepository turistaRepository;
    private final EstanciaRepository estanciaRepository;
    private final ViajeContratadoRepository viajeRepository;
    private final VueloTuristaRepository vueloTuristaRepository;
    private final UsuarioRepository usuarioRepository;
    private final SyncRegistroService syncRegistroService;

    public SyncServiceImpl(HotelRepository hotelRepository, SucursalRepository sucursalRepository,
                           VueloRepository vueloRepository, TuristaRepository turistaRepository,
                           EstanciaRepository estanciaRepository, ViajeContratadoRepository viajeRepository,
                           VueloTuristaRepository vueloTuristaRepository, UsuarioRepository usuarioRepository,
                           SyncRegistroService syncRegistroService) {
        this.hotelRepository = hotelRepository;
        this.sucursalRepository = sucursalRepository;
        this.vueloRepository = vueloRepository;
        this.turistaRepository = turistaRepository;
        this.estanciaRepository = estanciaRepository;
        this.viajeRepository = viajeRepository;
        this.vueloTuristaRepository = vueloTuristaRepository;
        this.usuarioRepository = usuarioRepository;
        this.syncRegistroService = syncRegistroService;
    }

    // Contexto de sincronización
    private record ContextoSync(Usuario usuario, String dispositivoId, LocalDateTime ahora) {
        public String username() {
            return usuario.getUsername();
        }
    }

    // Pull: descargar catálogos
    @Override
    @Transactional(readOnly = true)
    public SyncCatalogoResponseDTO obtenerCatalogos() {
        List<HotelDTO> hoteles = hotelRepository.findAll().stream().map(HotelDTO::fromEntity).toList();
        List<SucursalDTO> sucursales = sucursalRepository.findAll().stream().map(SucursalDTO::fromEntity).toList();
        List<VueloDTO> vuelos = vueloRepository.findAll().stream().map(VueloDTO::fromEntity).toList();
        return new SyncCatalogoResponseDTO(hoteles, sucursales, vuelos);
    }

    // Push: sincronizar registros pendientes
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public SyncViajesResponseDTO sincronizarViajes(SyncViajesRequestDTO request) {
        if (request == null) throw new IllegalArgumentException("El lote de sincronización no puede ser nulo.");

        String dispositivoId = SyncIdentity.validarUuid(request.getDispositivoId(), "dispositivo_id");
        Usuario usuario = obtenerUsuarioAutenticado();
        ContextoSync contexto = new ContextoSync(usuario, dispositivoId, LocalDateTime.now());

        List<SyncConfirmacionDTO> confirmaciones = new ArrayList<>();
        Set<String> registrosProcesados = new HashSet<>();
        Map<Integer, Vuelo> vuelosBloqueados = bloquearVuelos(request.getVuelosTurista());

        // 1. Validar y guardar turistas (mapeando ID local a remoto)
        if (request.getTuristas() != null) {
            for (TuristaDTO dto : request.getTuristas()) {
                if (dto == null) throw new IllegalArgumentException("El turista no puede ser nulo.");
                validarRegistroUnico(registrosProcesados, SyncRegistroService.TURISTA, dto.getCodigoTuristas());
                confirmaciones.add(procesarTurista(dto, contexto));
            }
        }

        // 2. Validar fechas, verificar hotel y guardar estancias
        if (request.getEstancias() != null) {
            for (EstanciaDTO dto : request.getEstancias()) {
                if (dto == null) throw new IllegalArgumentException("La estancia no puede ser nula.");
                validarRegistroUnico(registrosProcesados, SyncRegistroService.ESTANCIA, dto.getCodigoEstancia());
                confirmaciones.add(procesarEstancia(dto, contexto));
            }
        }

        // 3. Validar relaciones, sucursal y registrar viajes
        if (request.getViajesContratados() != null) {
            for (ViajeContratadoDTO dto : request.getViajesContratados()) {
                if (dto == null) throw new IllegalArgumentException("El viaje no puede ser nulo.");
                validarRegistroUnico(registrosProcesados, SyncRegistroService.VIAJE, dto.getCodigoViaje());
                confirmaciones.add(procesarViaje(dto, contexto));
            }
        }

        // 4. Validar plazas disponibles y registrar reservas de vuelos
        if (request.getVuelosTurista() != null) {
            for (VueloTuristaDTO dto : request.getVuelosTurista()) {
                if (dto == null) throw new IllegalArgumentException("La reserva no puede ser nula.");
                validarRegistroUnico(registrosProcesados, SyncRegistroService.RESERVA, dto.getCodigoVuelo());
                confirmaciones.add(procesarReserva(dto, contexto, vuelosBloqueados));
            }
        }

        int total = confirmaciones.size();
        String mensaje = total == 0
                ? "No había registros pendientes."
                : "Sincronización exitosa: " + total + " registro(s) confirmados.";

        return new SyncViajesResponseDTO(true, mensaje, total, confirmaciones);
    }

    // Valida, crea o actualiza el turista y registra su equivalencia
    private SyncConfirmacionDTO procesarTurista(TuristaDTO dto, ContextoSync contexto) {
        SyncValidation.validarTurista(dto.getNombreTurista(), dto.getApellidosTurista(),
                dto.getDireccionTurista(), dto.getTelefonoTurista());

        Integer idLocal = dto.getCodigoTuristas();
        Optional<Integer> idRemoto = buscarIdRemoto(contexto, SyncRegistroService.TURISTA, idLocal);

        Turista entity = idRemoto.isPresent()
                ? turistaRepository.findById(idRemoto.get())
                .orElseThrow(() -> new IllegalArgumentException("El turista remoto ya no existe."))
                : new Turista();

        entity.setNombreTurista(dto.getNombreTurista().trim());
        entity.setApellidosTurista(dto.getApellidosTurista().trim());
        entity.setDireccionTurista(limpiarTexto(dto.getDireccionTurista()));
        entity.setTelefonoTurista(limpiarTexto(dto.getTelefonoTurista()));
        entity.setEstadoSync(1);
        entity.setUltimaActualizacion(contexto.ahora());

        Turista guardado = turistaRepository.saveAndFlush(entity);
        return confirmarRegistro(contexto, SyncRegistroService.TURISTA, idLocal, guardado.getCodigoTuristas());
    }

    // Valida fechas, verifica el hotel y crea o actualiza la estancia
    private SyncConfirmacionDTO procesarEstancia(EstanciaDTO dto, ContextoSync contexto) {
        LocalDate entrada = SyncValidation.parseFecha(dto.getFechaEntrada(), "FechaEntrada");
        LocalDate salida = SyncValidation.parseFecha(dto.getFechaSalida(), "FechaSalida");
        SyncValidation.validarEstancia(entrada, salida, dto.getPension());

        Integer codigoHotel = dto.getHotelesCodigoHotel();
        if (codigoHotel == null || !hotelRepository.existsById(codigoHotel)) {
            throw new IllegalArgumentException("El hotel #" + codigoHotel + " no existe en el servidor.");
        }

        Integer idLocal = dto.getCodigoEstancia();
        Optional<Integer> idRemoto = buscarIdRemoto(contexto, SyncRegistroService.ESTANCIA, idLocal);

        Estancia entity = idRemoto.isPresent()
                ? estanciaRepository.findById(idRemoto.get())
                .orElseThrow(() -> new IllegalArgumentException("La estancia remota ya no existe."))
                : new Estancia();

        entity.setPension(dto.getPension().trim());
        entity.setFechaEntrada(entrada);
        entity.setFechaSalida(salida);
        entity.setHotelesCodigoHotel(codigoHotel);
        entity.setEstadoSync(1);
        entity.setUltimaActualizacion(contexto.ahora());

        Estancia guardada = estanciaRepository.saveAndFlush(entity);
        return confirmarRegistro(contexto, SyncRegistroService.ESTANCIA, idLocal, guardada.getCodigoEstancia());
    }

    // Resuelve IDs remotos, valida sucursal y crea o actualiza el viaje
    private SyncConfirmacionDTO procesarViaje(ViajeContratadoDTO dto, ContextoSync contexto) {
        Integer turistaId = resolverRelacion(contexto, SyncRegistroService.TURISTA, dto.getTuristasCodigoTuristas());
        Integer estanciaId = resolverRelacion(contexto, SyncRegistroService.ESTANCIA, dto.getEstanciasCodigoEstancia());
        Integer sucursalId = dto.getSucursalesCodigoSucursal();

        if (!turistaRepository.existsById(turistaId)) {
            throw new IllegalArgumentException("El turista remoto no existe.");
        }
        if (!estanciaRepository.existsById(estanciaId)) {
            throw new IllegalArgumentException("La estancia remota no existe.");
        }
        if (sucursalId == null || !sucursalRepository.existsById(sucursalId)) {
            throw new IllegalArgumentException("Sucursal inválida.");
        }
        validarSucursal(contexto.usuario(), sucursalId);

        Integer idLocal = dto.getCodigoViaje();
        Optional<Integer> idRemoto = buscarIdRemoto(contexto, SyncRegistroService.VIAJE, idLocal);

        ViajeContratado entity;
        if (idRemoto.isPresent()) {
            entity = viajeRepository.findById(idRemoto.get())
                    .orElseThrow(() -> new IllegalArgumentException("El viaje remoto ya no existe."));
            validarSucursal(contexto.usuario(), entity.getSucursalesCodigoSucursal());
        } else {
            entity = new ViajeContratado();
        }

        entity.setTuristasCodigoTuristas(turistaId);
        entity.setSucursalesCodigoSucursal(sucursalId);
        entity.setEstanciasCodigoEstancia(estanciaId);
        // No sobrescribir rutas multimedia remotas con rutas locales de Android
        entity.setEstadoSync(1);
        entity.setUltimaActualizacion(contexto.ahora());

        ViajeContratado guardado = viajeRepository.saveAndFlush(entity);
        return confirmarRegistro(contexto, SyncRegistroService.VIAJE, idLocal, guardado.getCodigoViaje());
    }

    // Valida el viaje y asientos del vuelo, o confirma si es reintento idempotente
    private SyncConfirmacionDTO procesarReserva(VueloTuristaDTO dto, ContextoSync contexto,
                                                Map<Integer, Vuelo> vuelosBloqueados) {
        Integer viajeId = resolverRelacion(contexto, SyncRegistroService.VIAJE, dto.getViajesContratadosCodigoViaje());
        ViajeContratado viaje = viajeRepository.findById(viajeId)
                .orElseThrow(() -> new IllegalArgumentException("El viaje remoto no existe."));
        validarSucursal(contexto.usuario(), viaje.getSucursalesCodigoSucursal());

        Integer numeroVuelo = dto.getVuelosNumeroVuelo();
        String clase = SyncValidation.normalizarClase(dto.getClase());
        Integer idLocal = dto.getCodigoVuelo();
        Optional<Integer> idRemoto = buscarIdRemoto(contexto, SyncRegistroService.RESERVA, idLocal);

        // Si la reserva ya existe, reconocer el reintento sin volver a descontar plaza
        if (idRemoto.isPresent()) {
            VueloTurista existente = vueloTuristaRepository.findById(idRemoto.get())
                    .orElseThrow(() -> new IllegalArgumentException("La reserva remota ya no existe."));

            boolean mismaReserva = Objects.equals(existente.getVuelosNumeroVuelo(), numeroVuelo)
                    && Objects.equals(existente.getViajesContratadosCodigoViaje(), viajeId)
                    && clase.equalsIgnoreCase(existente.getClase());

            if (!mismaReserva) {
                throw new IllegalArgumentException("No se permite modificar una reserva ya sincronizada mediante PUSH.");
            }
            return confirmarRegistro(contexto, SyncRegistroService.RESERVA, idLocal, existente.getCodigoVuelo());
        }

        // Evita duplicar una reserva del mismo viaje en el mismo vuelo
        if (vueloTuristaRepository.existsByVuelosNumeroVueloAndViajesContratadosCodigoViaje(numeroVuelo, viajeId)) {
            throw new IllegalArgumentException("El viaje ya tiene una reserva para el vuelo #" + numeroVuelo);
        }

        // Reserva nueva: validar capacidad en el vuelo bloqueado
        Vuelo vuelo = vuelosBloqueados.get(numeroVuelo);
        if (vuelo == null) {
            throw new IllegalArgumentException("El vuelo #" + numeroVuelo + " no existe.");
        }

        long reservadasTotales = vueloTuristaRepository.countByVuelosNumeroVuelo(numeroVuelo);
        long reservadasTurista = vueloTuristaRepository.countByVuelosNumeroVueloAndClaseIgnoreCase(numeroVuelo, "Turista");
        SyncValidation.validarPlazas(numeroVuelo, vuelo.getPlazasTotales(), vuelo.getPlazasTurista(),
                reservadasTotales, reservadasTurista, clase);

        VueloTurista entity = new VueloTurista();
        entity.setClase(clase);
        entity.setVuelosNumeroVuelo(numeroVuelo);
        entity.setViajesContratadosCodigoViaje(viajeId);
        entity.setEstadoSync(1);
        entity.setUltimaActualizacion(contexto.ahora());

        VueloTurista guardado = vueloTuristaRepository.saveAndFlush(entity);
        return confirmarRegistro(contexto, SyncRegistroService.RESERVA, idLocal, guardado.getCodigoVuelo());
    }

    // Busca el ID remoto equivalente registrado previamente
    private Optional<Integer> buscarIdRemoto(ContextoSync contexto, String tipoEntidad, Integer idLocal) {
        return syncRegistroService.obtenerIdRemoto(contexto.username(), contexto.dispositivoId(), tipoEntidad, idLocal);
    }

    // Resuelve el ID remoto de una entidad relacionada
    private Integer resolverRelacion(ContextoSync contexto, String tipoEntidad, Integer idLocal) {
        return syncRegistroService.resolverIdRemoto(contexto.username(), contexto.dispositivoId(), tipoEntidad, idLocal);
    }

    // Registra la equivalencia local-remoto y devuelve la confirmación
    private SyncConfirmacionDTO confirmarRegistro(ContextoSync contexto, String tipoEntidad,
                                                  Integer idLocal, Integer idRemoto) {
        syncRegistroService.registrarEquivalencia(contexto.username(), contexto.dispositivoId(), tipoEntidad, idLocal, idRemoto);
        return new SyncConfirmacionDTO(tipoEntidad, idLocal, idRemoto);
    }

    // Bloquea los vuelos involucrados en orden ascendente para evitar deadlocks
    private Map<Integer, Vuelo> bloquearVuelos(List<VueloTuristaDTO> reservas) {
        Map<Integer, Vuelo> resultado = new HashMap<>();
        if (reservas == null || reservas.isEmpty()) return resultado;

        Set<Integer> numerosVuelo = new TreeSet<>();
        for (VueloTuristaDTO reserva : reservas) {
            if (reserva == null || reserva.getVuelosNumeroVuelo() == null || reserva.getVuelosNumeroVuelo() <= 0) {
                throw new IllegalArgumentException("Número de vuelo inválido.");
            }
            SyncValidation.normalizarClase(reserva.getClase());
            numerosVuelo.add(reserva.getVuelosNumeroVuelo());
        }

        for (Integer numeroVuelo : numerosVuelo) {
            Vuelo vuelo = vueloRepository.buscarConBloqueo(numeroVuelo)
                    .orElseThrow(() -> new IllegalArgumentException("Vuelo #" + numeroVuelo + " no existe."));
            resultado.put(numeroVuelo, vuelo);
        }
        return resultado;
    }

    // Obtiene y bloquea el usuario autenticado verificando su rol
    private Usuario obtenerUsuarioAutenticado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new AccessDeniedException("Se requiere una sesión autenticada.");
        }

        Usuario usuario = usuarioRepository.buscarConBloqueo(auth.getName())
                .orElseThrow(() -> new AccessDeniedException("El usuario no existe."));

        if (!"AGENTE".equalsIgnoreCase(usuario.getRol()) && !"ADMIN".equalsIgnoreCase(usuario.getRol())) {
            throw new AccessDeniedException("El usuario no tiene permisos para sincronizar contrataciones.");
        }
        return usuario;
    }

    // Verifica que un agente solo opere sobre su propia sucursal
    private void validarSucursal(Usuario usuario, Integer codigoSucursal) {
        if ("AGENTE".equalsIgnoreCase(usuario.getRol())
                && (usuario.getCodigoSucursal() == null || !Objects.equals(usuario.getCodigoSucursal(), codigoSucursal))) {
            throw new AccessDeniedException("El agente no puede gestionar viajes de otra sucursal.");
        }
    }

    // Evita que un mismo ID local venga duplicado dentro del lote
    private void validarRegistroUnico(Set<String> procesados, String tipoEntidad, Integer idLocal) {
        if (idLocal == null || idLocal <= 0) {
            throw new IllegalArgumentException("Identificador local inválido para " + tipoEntidad);
        }
        String clave = tipoEntidad + ":" + idLocal;
        if (!procesados.add(clave)) {
            throw new IllegalArgumentException("Registro duplicado dentro del lote: " + clave);
        }
    }

    private String limpiarTexto(String texto) {
        return texto != null ? texto.trim() : null;
    }
}