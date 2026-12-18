package com.example.gametracker.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

// Consultas de la wishlist. Todas reciben el usuario activo
// para no mezclar las listas de unos usuarios con otros
@Dao
interface WishlistDao {

    // Guarda un juego en la wishlist
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(juego: WishlistJuego)

    // Borra un juego de la wishlist de ese usuario
    @Query("DELETE FROM wishlist WHERE usuario = :usuario AND gameId = :gameId")
    suspend fun eliminar(usuario: String, gameId: String)

    // Cuenta cuantos juegos tiene guardados el usuario
    @Query("SELECT COUNT(*) FROM wishlist WHERE usuario = :usuario")
    suspend fun contar(usuario: String): Int

    // Devuelve 1 si el juego ya esta en la wishlist y 0 si no
    @Query("SELECT COUNT(*) FROM wishlist WHERE usuario = :usuario AND gameId = :gameId")
    suspend fun existe(usuario: String, gameId: String): Int

    // Lista los juegos del usuario, filtrando por el texto del buscador
    @Query("SELECT * FROM wishlist WHERE usuario = :usuario AND titulo LIKE '%' || :texto || '%' ORDER BY titulo")
    suspend fun listar(usuario: String, texto: String): List<WishlistJuego>
}
