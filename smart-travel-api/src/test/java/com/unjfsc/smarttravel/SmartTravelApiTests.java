package com.unjfsc.smarttravel;

import com.unjfsc.smarttravel.dto.*;
import com.unjfsc.smarttravel.entities.Vuelo;
import com.unjfsc.smarttravel.repositories.VueloRepository;
import com.unjfsc.smarttravel.services.AuthService;
import com.unjfsc.smarttravel.services.SyncService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class SmartTravelApiTests {

    @Autowired
    private AuthService authService;

    @Autowired
    private SyncService syncService;

    @Autowired
    private VueloRepository vueloRepository;

    @Test
    void loginExitosoDevuelveJwtYUsuario() {
        LoginRequestDTO req = new LoginRequestDTO();
        req.setUsername("agente1");
        req.setPassword("1234");

        LoginResponseDTO res = authService.login(req);

        assertNotNull(res.getToken());
        assertFalse(res.getToken().isEmpty());
        assertNotNull(res.getUsuario());
        assertEquals("agente1", res.getUsuario().getUsername());
        assertEquals("AGENTE", res.getUsuario().getRol());
    }

    @Test
    void loginIncorrectoLanzaBadCredentials() {
        LoginRequestDTO req = new LoginRequestDTO();
        req.setUsername("agente1");
        req.setPassword("clave_mal");

        assertThrows(BadCredentialsException.class, () -> authService.login(req));
    }

    @Test
    void obtenerCatalogosDevuelveHotelesSucursalesYVuelos() {
        SyncCatalogoResponseDTO catalogos = syncService.obtenerCatalogos();

        assertFalse(catalogos.getHoteles().isEmpty());
        assertFalse(catalogos.getSucursales().isEmpty());
        assertFalse(catalogos.getVuelos().isEmpty());
    }

    @Test
    void syncViajesValidoGuardaLoteYRemapeaIds() {
        TuristaDTO t = new TuristaDTO();
        t.setCodigoTuristas(99);
        t.setNombreTurista("Elena");
        t.setApellidosTurista("Paredes Soto");
        t.setDireccionTurista("Av. Perú 123");
        t.setTelefonoTurista("999888777");

        EstanciaDTO e = new EstanciaDTO();
        e.setCodigoEstancia(88);
        e.setPension("Completa");
        e.setFechaEntrada("2026-12-20");
        e.setFechaSalida("2026-12-25");
        e.setHotelesCodigoHotel(1);

        ViajeContratadoDTO vc = new ViajeContratadoDTO();
        vc.setCodigoViaje(77);
        vc.setTuristasCodigoTuristas(99);
        vc.setSucursalesCodigoSucursal(1);
        vc.setEstanciasCodigoEstancia(88);

        VueloTuristaDTO vt = new VueloTuristaDTO();
        vt.setCodigoVuelo(66);
        vt.setClase("Turista");
        vt.setVuelosNumeroVuelo(101);
        vt.setViajesContratadosCodigoViaje(77);

        SyncViajesRequestDTO req = new SyncViajesRequestDTO();
        req.setTuristas(List.of(t));
        req.setEstancias(List.of(e));
        req.setViajesContratados(List.of(vc));
        req.setVuelosTurista(List.of(vt));

        SyncViajesResponseDTO res = syncService.sincronizarViajes(req);

        assertTrue(res.isSuccess());
        assertEquals(4, res.getSincronizados());
    }

    @Test
    void syncViajesRechazaFechaSalidaAnteriorOIgualAEntrada() {
        EstanciaDTO e = new EstanciaDTO();
        e.setCodigoEstancia(50);
        e.setPension("Media");
        e.setFechaEntrada("2026-12-25");
        e.setFechaSalida("2026-12-20");
        e.setHotelesCodigoHotel(1);

        SyncViajesRequestDTO req = new SyncViajesRequestDTO();
        req.setEstancias(List.of(e));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> syncService.sincronizarViajes(req));
        assertTrue(ex.getMessage().contains("FechaSalida"));
    }

    @Test
    void syncViajesRechazaVueloSinPlazasTurista() {
        Vuelo vueloLleno = new Vuelo();
        vueloLleno.setNumeroVuelo(999);
        vueloLleno.setFechaVuelo(LocalDate.of(2026, 12, 28));
        vueloLleno.setHoraVuelo(LocalTime.of(10, 0));
        vueloLleno.setOrigenVuelo("Lima");
        vueloLleno.setDestinoVuelo("Piura");
        vueloLleno.setPlazasTotales(2);
        vueloLleno.setPlazasTurista(0);
        vueloRepository.save(vueloLleno);

        VueloTuristaDTO vt = new VueloTuristaDTO();
        vt.setClase("Turista");
        vt.setVuelosNumeroVuelo(999);
        vt.setViajesContratadosCodigoViaje(1);

        SyncViajesRequestDTO req = new SyncViajesRequestDTO();
        req.setVuelosTurista(List.of(vt));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> syncService.sincronizarViajes(req));
        assertTrue(ex.getMessage().contains("PlazasTurista"));
    }
}
