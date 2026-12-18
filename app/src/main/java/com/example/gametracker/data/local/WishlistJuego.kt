package com.example.gametracker.data.local

import androidx.room.Entity

// Tabla de la wishlist. La clave es usuario + gameId,
// asi cada usuario tiene su propia lista independiente
@Entity(tableName = "wishlist", primaryKeys = ["usuario", "gameId"])
data class WishlistJuego(
    val usuario: String,
    val gameId: String,
    val titulo: String,
    val thumb: String
)
