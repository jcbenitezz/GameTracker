package com.example.gametracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla de usuarios. El nombre es la clave primaria
@Entity(tableName = "usuarios")
data class Usuario(
    @PrimaryKey val nombre: String
)
