package com.unjfsc.smarttravel.config;

import com.unjfsc.smarttravel.entities.*;
import com.unjfsc.smarttravel.repositories.*;
import com.unjfsc.smarttravel.security.HashUtil;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import com.unjfsc.smarttravel.util.SyncIdentity;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Carga los datos iniciales en MySQL si las tablas base están vacías,
 * asegurando coherencia con los catálogos semilla de Room local.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final SucursalRepository sucursalRepository;
    private final HotelRepository hotelRepository;
    private final VueloRepository vueloRepository;
    private final UsuarioRepository usuarioRepository;
    private final TuristaRepository turistaRepository;
    private final EstanciaRepository estanciaRepository;
    private final ViajeContratadoRepository viajeRepository;
    private final VueloTuristaRepository vueloTuristaRepository;

    public DataInitializer(SucursalRepository sucursalRepository,
                           HotelRepository hotelRepository,
                           VueloRepository vueloRepository,
                           UsuarioRepository usuarioRepository,
                           TuristaRepository turistaRepository,
                           EstanciaRepository estanciaRepository,
                           ViajeContratadoRepository viajeRepository,
                           VueloTuristaRepository vueloTuristaRepository) {
        this.sucursalRepository = sucursalRepository;
        this.hotelRepository = hotelRepository;
        this.vueloRepository = vueloRepository;
        this.usuarioRepository = usuarioRepository;
        this.turistaRepository = turistaRepository;
        this.estanciaRepository = estanciaRepository;
        this.viajeRepository = viajeRepository;
        this.vueloTuristaRepository = vueloTuristaRepository;
    }

    @Override
    public void run(String... args) {
        if (sucursalRepository.count() == 0) {
            Sucursal s1 = crearSucursal("Av. 28 de Julio 450, Huacho", "987654321", -11.1067, -77.6050);
            Sucursal s2 = crearSucursal("Av. Larco 780, Miraflores, Lima", "912345678", -12.1219, -77.0297);
            Sucursal s3 = crearSucursal("Av. El Sol 320, Cusco", "945678901", -13.5183, -71.9781);
            sucursalRepository.saveAll(List.of(s1, s2, s3));
        }

        if (hotelRepository.count() == 0) {
            hotelRepository.saveAll(List.of(
                    crearHotel("Hotel Costa del Sol", "Malecón Roca 120", "Huacho", "012321001", 40, -11.1089, -77.6114),
                    crearHotel("Hotel Miraflores Park", "Av. Malecón de la Reserva 1035", "Lima", "016104000", 85, -12.1310, -77.0303),
                    crearHotel("Palacio del Inka Hotel", "Plazoleta Santo Domingo 259", "Cusco", "084231961", 60, -13.5200, -71.9756),
                    crearHotel("Casa Andina Select Arequipa", "Plaza de Armas 150", "Arequipa", "054214455", 50, -16.3989, -71.5350),
                    crearHotel("Hotel Paracas Luxury", "Av. Paracas 173", "Paracas", "056581333", 45, -13.8359, -76.2517)
            ));
        }

        if (vueloRepository.count() == 0) {
            vueloRepository.saveAll(List.of(
                    crearVuelo(101, LocalDate.of(2026, 12, 10), LocalTime.of(8, 30), "Lima", "Cusco", 120, 90),
                    crearVuelo(202, LocalDate.of(2026, 12, 12), LocalTime.of(14, 15), "Lima", "Arequipa", 100, 75),
                    crearVuelo(303, LocalDate.of(2026, 12, 15), LocalTime.of(18, 0), "Cusco", "Lima", 120, 90),
                    crearVuelo(404, LocalDate.of(2026, 12, 18), LocalTime.of(9, 45), "Lima", "Iquitos", 90, 70)
            ));
        }

        if (usuarioRepository.count() == 0) {
            List<Sucursal> sucursales = sucursalRepository.findAll();
            Integer suc1 = sucursales.size() > 0 ? sucursales.get(0).getCodigoSucursal() : null;
            Integer suc2 = sucursales.size() > 1 ? sucursales.get(1).getCodigoSucursal() : null;
            usuarioRepository.saveAll(List.of(
                    crearUsuario("agente1", "1234", "AGENTE", suc1),
                    crearUsuario("admin", "admin123", "ADMIN", suc2),
                    crearUsuario("turista1", "1234", "TURISTA", null)
            ));
        }

        if (turistaRepository.count() == 0 && hotelRepository.count() > 0 && sucursalRepository.count() > 0) {
            Turista t1 = new Turista();
            t1.setUuid(SyncIdentity.TURISTA_INICIAL);
            t1.setNombreTurista("Carlos");
            t1.setApellidosTurista("Mendoza Quispe");
            t1.setDireccionTurista("Jr. Libertad 234, Huacho");
            t1.setTelefonoTurista("987112233");
            t1.setEstadoSync(1);
            t1.setUltimaActualizacion(LocalDateTime.now());
            t1 = turistaRepository.save(t1);

            List<Hotel> hoteles = hotelRepository.findAll();
            Hotel hotelCusco = hoteles.size() >= 3 ? hoteles.get(2) : hoteles.get(0);
            Sucursal suc1 = sucursalRepository.findAll().get(0);

            Estancia e1 = new Estancia();
            e1.setUuid(SyncIdentity.ESTANCIA_INICIAL);
            e1.setPension("Completa");
            e1.setFechaEntrada(LocalDate.of(2026, 12, 10));
            e1.setFechaSalida(LocalDate.of(2026, 12, 15));
            e1.setHotelesCodigoHotel(hotelCusco.getCodigoHotel());
            e1.setEstadoSync(1);
            e1.setUltimaActualizacion(LocalDateTime.now());
            e1 = estanciaRepository.save(e1);

            ViajeContratado vc1 = new ViajeContratado();
            vc1.setUuid(SyncIdentity.VIAJE_INICIAL);
            vc1.setTuristasCodigoTuristas(t1.getCodigoTuristas());
            vc1.setSucursalesCodigoSucursal(suc1.getCodigoSucursal());
            vc1.setEstanciasCodigoEstancia(e1.getCodigoEstancia());
            vc1.setEstadoSync(1);
            vc1.setUltimaActualizacion(LocalDateTime.now());
            vc1 = viajeRepository.save(vc1);

            VueloTurista vt1 = new VueloTurista();
            vt1.setUuid(SyncIdentity.RESERVA_INICIAL);
            vt1.setClase("Turista");
            vt1.setVuelosNumeroVuelo(101);
            vt1.setViajesContratadosCodigoViaje(vc1.getCodigoViaje());
            vt1.setEstadoSync(1);
            vt1.setUltimaActualizacion(LocalDateTime.now());
            vueloTuristaRepository.save(vt1);
        }
    }

    private Sucursal crearSucursal(String dir, String tel, double lat, double lng) {
        Sucursal s = new Sucursal();
        s.setDireccionSucursal(dir);
        s.setTelefonoSucursal(tel);
        s.setLatitud(lat);
        s.setLongitud(lng);
        return s;
    }

    private Hotel crearHotel(String nombre, String dir, String ciudad, String tel, int plazas, double lat, double lng) {
        Hotel h = new Hotel();
        h.setNombreHotel(nombre);
        h.setDireccionHotel(dir);
        h.setCiudadHotel(ciudad);
        h.setTelefonoHotel(tel);
        h.setPlazasHotel(plazas);
        h.setLatitud(lat);
        h.setLongitud(lng);
        return h;
    }

    private Vuelo crearVuelo(int num, LocalDate fecha, LocalTime hora, String origen, String destino, int totales, int turista) {
        Vuelo v = new Vuelo();
        v.setNumeroVuelo(num);
        v.setFechaVuelo(fecha);
        v.setHoraVuelo(hora);
        v.setOrigenVuelo(origen);
        v.setDestinoVuelo(destino);
        v.setPlazasTotales(totales);
        v.setPlazasTurista(turista);
        return v;
    }

    private Usuario crearUsuario(String username, String passwordPlano, String rol, Integer codSucursal) {
        Usuario u = new Usuario();
        u.setUsername(username);
        u.setPasswordHash(HashUtil.sha256(passwordPlano));
        u.setRol(rol);
        u.setCodigoSucursal(codSucursal);
        return u;
    }
}
