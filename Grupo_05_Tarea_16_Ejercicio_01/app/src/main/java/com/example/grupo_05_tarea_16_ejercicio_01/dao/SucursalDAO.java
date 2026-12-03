package com.example.grupo_05_tarea_16_ejercicio_01.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Upsert;

import com.example.grupo_05_tarea_16_ejercicio_01.modelo.Sucursal;

import java.util.List;

@Dao
public interface SucursalDAO {

    @Query("SELECT * FROM Sucursales ORDER BY CodigoSucursal")
    List<Sucursal> getAll();

    @Query("SELECT * FROM Sucursales WHERE CodigoSucursal = :codigo LIMIT 1")
    Sucursal getById(int codigo);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Sucursal sucursal);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Sucursal> sucursales);

    @Upsert
    void upsertAll(List<Sucursal> sucursales);

    @Update
    void update(Sucursal sucursal);

    @Query("UPDATE Sucursales SET latitud = :latitud, longitud = :longitud WHERE CodigoSucursal = :codigo")
    void actualizarCoordenadas(int codigo, double latitud, double longitud);
}
