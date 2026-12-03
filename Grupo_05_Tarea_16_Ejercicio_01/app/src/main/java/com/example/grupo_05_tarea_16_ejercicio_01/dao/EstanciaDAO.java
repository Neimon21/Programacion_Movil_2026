package com.example.grupo_05_tarea_16_ejercicio_01.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.grupo_05_tarea_16_ejercicio_01.modelo.Estancia;

import java.util.List;

@Dao
public interface EstanciaDAO {

    @Query("SELECT * FROM Estancias ORDER BY CodigoEstancia DESC")
    List<Estancia> getAll();

    @Query("SELECT * FROM Estancias WHERE CodigoEstancia = :codigo LIMIT 1")
    Estancia getById(int codigo);

    @Query("SELECT * FROM Estancias WHERE estado_sync = 0")
    List<Estancia> getPendientesSync();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Estancia estancia);

    @Update
    void update(Estancia estancia);

    @Query("UPDATE Estancias SET estado_sync = 1, ultima_actualizacion = :fecha WHERE CodigoEstancia = :codigo")
    void marcarSincronizado(int codigo, String fecha);
}
