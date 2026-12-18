package com.example.gametracker

import kotlin.math.roundToInt

// Funciones pequenas para escribir precios y descuentos
object Formato {

    // Pone el simbolo $ delante del precio
    fun precio(valor: String?): String {
        return if (valor.isNullOrBlank()) "-" else "$" + valor
    }

    // Convierte 75.01 en -75%
    fun descuento(ahorro: String?): String {
        val numero = ahorro?.toDoubleOrNull()?.roundToInt() ?: 0
        return "-" + numero + "%"
    }
}
