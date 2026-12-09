package com.unjfsc.smarttravel.repositories;

import com.unjfsc.smarttravel.entities.Vuelo;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface VueloRepository extends JpaRepository<Vuelo, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM Vuelo v WHERE v.numeroVuelo = :numeroVuelo")
    Optional<Vuelo> buscarConBloqueo(@Param("numeroVuelo") Integer numeroVuelo);
}
