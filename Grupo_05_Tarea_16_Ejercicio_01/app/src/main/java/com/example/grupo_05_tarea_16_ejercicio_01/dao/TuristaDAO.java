package com.example.grupo_05_tarea_16_ejercicio_01.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.example.grupo_05_tarea_16_ejercicio_01.modelo.Turista;
import java.util.List;

@Dao
public interface TuristaDAO {

    @Query("SELECT * FROM Turistas ORDER BY ApellidosTurista, NombreTurista")
    List<Turista> getAll();

    @Query("SELECT * FROM Turistas ORDER BY ApellidosTurista, NombreTurista")
    LiveData<List<Turista>> observarTodos();

    @Query("SELECT * FROM Turistas WHERE CodigoTuristas = :codigo LIMIT 1")
    Turista getById(int codigo);

    @Query("SELECT * FROM Turistas WHERE estado_sync = 0")
    List<Turista> getPendientesSync();

    @Query("SELECT COUNT(*) FROM Turistas WHERE estado_sync = 0")
    LiveData<Integer> observarCantidadPendientes();

    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insert(Turista turista);

    @Update
    void update(Turista turista);

    @Query("UPDATE Turistas SET estado_sync = 1, ultima_actualizacion = :fecha WHERE CodigoTuristas = :codigo")
    void marcarSincronizado(int codigo, String fecha);
}
