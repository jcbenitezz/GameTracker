package com.example.gametracker.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

// Consultas de la tabla usuarios
@Dao
interface UsuarioDao {

    // Busca un usuario por su nombre (devuelve null si no existe)
    @Query("SELECT * FROM usuarios WHERE nombre = :nombre LIMIT 1")
    suspend fun buscar(nombre: String): Usuario?

    // Guarda un usuario nuevo
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertar(usuario: Usuario)
}
