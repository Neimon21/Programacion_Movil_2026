package com.unjfsc.smarttravel.repositories;

import com.unjfsc.smarttravel.entities.VueloTurista;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VueloTuristaRepository extends JpaRepository<VueloTurista, Integer> {

    long countByVuelosNumeroVuelo(Integer numeroVuelo);
    long countByVuelosNumeroVueloAndClaseIgnoreCase(Integer numeroVuelo, String clase);
    boolean existsByVuelosNumeroVueloAndViajesContratadosCodigoViaje(Integer numeroVuelo, Integer codigoViaje);
}
