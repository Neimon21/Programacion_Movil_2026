package com.example.grupo_05_tarea_16_ejercicio_01.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Upsert;

import com.example.grupo_05_tarea_16_ejercicio_01.modelo.Hotel;

import java.util.List;

@Dao
public interface HotelDAO {

    @Query("SELECT * FROM Hoteles ORDER BY NombreHotel")
    List<Hotel> getAll();

    @Query("SELECT * FROM Hoteles WHERE CodigoHotel = :codigo LIMIT 1")
    Hotel getById(int codigo);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Hotel hotel);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Hotel> hoteles);

    @Upsert
    void upsertAll(List<Hotel> hoteles);

    @Update
    void update(Hotel hotel);

    @Query("UPDATE Hoteles SET latitud = :latitud, longitud = :longitud WHERE CodigoHotel = :codigo")
    void actualizarCoordenadas(int codigo, double latitud, double longitud);
}
