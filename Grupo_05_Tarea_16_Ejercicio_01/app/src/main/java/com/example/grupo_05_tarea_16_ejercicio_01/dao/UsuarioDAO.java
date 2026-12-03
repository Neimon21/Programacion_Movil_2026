package com.example.grupo_05_tarea_16_ejercicio_01.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.grupo_05_tarea_16_ejercicio_01.modelo.Usuario;

import java.util.List;

@Dao
public interface UsuarioDAO {

    @Query("SELECT * FROM Usuarios WHERE username = :username AND password_hash = :passwordHash LIMIT 1")
    Usuario login(String username, String passwordHash);

    @Query("SELECT * FROM Usuarios WHERE username = :username LIMIT 1")
    Usuario getByUsername(String username);

    @Query("SELECT * FROM Usuarios WHERE id_usuario = :id LIMIT 1")
    Usuario getById(int id);

    @Query("SELECT * FROM Usuarios")
    List<Usuario> getAll();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Usuario usuario);
}
