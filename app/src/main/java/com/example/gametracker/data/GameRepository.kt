package com.example.gametracker.data

import com.example.gametracker.data.local.AppDatabase
import com.example.gametracker.data.local.Usuario
import com.example.gametracker.data.local.WishlistJuego
import com.example.gametracker.data.remote.DetalleJuego
import com.example.gametracker.data.remote.Oferta
import com.example.gametracker.data.remote.RetrofitClient
import com.example.gametracker.data.remote.Tienda

// Repositorio: es el unico sitio que habla con la base de datos y con la API.
// Los ViewModels usan esta clase y nunca llaman a Room o Retrofit directamente
class GameRepository(db: AppDatabase) {

    private val api = RetrofitClient.api
    private val usuarioDao = db.usuarioDao()
    private val wishlistDao = db.wishlistDao()

    // ---------- Usuarios (Room) ----------

    suspend fun buscarUsuario(nombre: String): Usuario? = usuarioDao.buscar(nombre)

    suspend fun crearUsuario(nombre: String) = usuarioDao.insertar(Usuario(nombre))

    // ---------- Wishlist (Room) ----------

    suspend fun contarWishlist(usuario: String): Int = wishlistDao.contar(usuario)

    suspend fun listarWishlist(usuario: String, texto: String): List<WishlistJuego> =
        wishlistDao.listar(usuario, texto)

    suspend fun estaEnWishlist(usuario: String, gameId: String): Boolean =
        wishlistDao.existe(usuario, gameId) > 0

    suspend fun guardar(juego: WishlistJuego) = wishlistDao.insertar(juego)

    suspend fun quitar(usuario: String, gameId: String) = wishlistDao.eliminar(usuario, gameId)

    // ---------- API (Retrofit) ----------

    // Pide una pagina de ofertas. El numero 1 es la tienda Steam
    suspend fun ofertas(texto: String, pagina: Int, tamano: Int): List<Oferta> {
        val titulo = if (texto.isBlank()) null else texto
        return api.ofertas(titulo, pagina, tamano, 1)
    }

    suspend fun detalle(id: String): DetalleJuego = api.detalle(id)

    suspend fun tiendas(): List<Tienda> = api.tiendas()
}
