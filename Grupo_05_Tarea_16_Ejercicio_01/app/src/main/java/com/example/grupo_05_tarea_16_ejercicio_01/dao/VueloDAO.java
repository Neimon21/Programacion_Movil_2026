package com.example.grupo_05_tarea_16_ejercicio_01.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Upsert;

import com.example.grupo_05_tarea_16_ejercicio_01.modelo.Vuelo;

import java.util.List;

@Dao
public interface VueloDAO {

    @Query("SELECT * FROM Vuelos ORDER BY FechaVuelo, HoraVuelo")
    List<Vuelo> getAll();

    @Query("SELECT * FROM Vuelos WHERE NumeroVuelo = :numeroVuelo LIMIT 1")
    Vuelo getByNumero(int numeroVuelo);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Vuelo vuelo);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Vuelo> vuelos);

    @Upsert
    void upsertAll(List<Vuelo> vuelos);

    @Update
    void update(Vuelo vuelo);
}
