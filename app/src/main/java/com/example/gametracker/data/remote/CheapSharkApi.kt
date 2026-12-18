package com.example.gametracker.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

//Modelos: asi llegan los datos de la API CheapShark

// Un juego con su oferta (lista del catalogo)
data class Oferta(
    val dealID: String?,
    val gameID: String,
    val title: String,
    val salePrice: String?,
    val normalPrice: String?,
    val savings: String?,
    val thumb: String?,
    val steamAppID: String?
)

// Detalle completo de un juego
data class DetalleJuego(
    val info: InfoJuego,
    val cheapestPriceEver: PrecioMinimo?,
    val deals: List<OfertaTienda>?
)

data class InfoJuego(
    val title: String,
    val steamAppID: String?,
    val thumb: String?
) {
    // Si el juego esta en Steam usamos la imagen grande, si no la miniatura
    fun portada(): String {
        return if (!steamAppID.isNullOrBlank()) {
            "https://cdn.cloudflare.steamstatic.com/steam/apps/$steamAppID/header.jpg"
        } else {
            thumb.orEmpty()
        }
    }
}

// Precio mas bajo de la historia
data class PrecioMinimo(
    val price: String?,
    val date: Long?
)

// Oferta de una tienda concreta
data class OfertaTienda(
    val storeID: String,
    val dealID: String?,
    val price: String,
    val retailPrice: String?,
    val savings: String?
)

// Nombre de cada tienda
data class Tienda(
    val storeID: String,
    val storeName: String
)

// Llamadas a la API
interface CheapSharkApi {

    // Lista de ofertas por paginas
    @GET("deals")
    suspend fun ofertas(
        @Query("title") titulo: String?,
        @Query("pageNumber") pagina: Int,
        @Query("pageSize") tamano: Int,
        @Query("storeID") tienda: Int
    ): List<Oferta>

    // Detalle de un juego con todas sus ofertas
    @GET("games")
    suspend fun detalle(@Query("id") id: String): DetalleJuego

    // Lista de tiendas para saber sus nombres
    @GET("stores")
    suspend fun tiendas(): List<Tienda>
}
