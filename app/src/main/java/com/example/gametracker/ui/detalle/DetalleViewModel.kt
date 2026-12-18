package com.example.gametracker.ui.detalle

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.gametracker.Formato
import com.example.gametracker.data.GameRepository
import com.example.gametracker.data.local.AppDatabase
import com.example.gametracker.data.local.WishlistJuego
import com.example.gametracker.data.remote.DetalleJuego
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Una oferta lista para mostrar en la pestana Ofertas
data class OfertaMostrada(
    val tienda: String,
    val precio: String,
    val descuento: String
)

// ViewModel del detalle. Lo comparten las tres pestanas
class DetalleViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = GameRepository(AppDatabase.obtener(app))

    private var usuario = ""
    private var gameId = ""

    private val _detalle = MutableLiveData<DetalleJuego?>()
    val detalle: LiveData<DetalleJuego?> = _detalle

    private val _ofertas = MutableLiveData<List<OfertaMostrada>>(emptyList())
    val ofertas: LiveData<List<OfertaMostrada>> = _ofertas

    private val _enWishlist = MutableLiveData(false)
    val enWishlist: LiveData<Boolean> = _enWishlist

    private val _cargando = MutableLiveData(true)
    val cargando: LiveData<Boolean> = _cargando

    private val _error = MutableLiveData(false)
    val error: LiveData<Boolean> = _error

    // Se llama una vez con el usuario y el juego elegido
    fun iniciar(usuarioActivo: String, id: String) {
        if (gameId == id) return
        usuario = usuarioActivo
        gameId = id
        cargar()
    }

    // Pide el detalle a la API y mira en Room si esta en la wishlist
    fun cargar() {
        _cargando.value = true
        _error.value = false
        viewModelScope.launch {
            try {
                val datos = repo.detalle(gameId)
                val nombres = nombresDeTiendas()

                // Convertimos cada oferta a texto y las ordenamos de barata a cara
                _ofertas.value = datos.deals.orEmpty()
                    .sortedBy { it.price.toDoubleOrNull() ?: Double.MAX_VALUE }
                    .map {
                        OfertaMostrada(
                            tienda = nombres[it.storeID] ?: "Tienda " + it.storeID,
                            precio = Formato.precio(it.price),
                            descuento = Formato.descuento(it.savings)
                        )
                    }
                _detalle.value = datos
                _enWishlist.value = repo.estaEnWishlist(usuario, gameId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = true
            } finally {
                _cargando.value = false
            }
        }
    }

    // Boton de la pestana Gestion: anade o elimina el juego en Room
    fun alternarWishlist() {
        val datos = _detalle.value ?: return
        viewModelScope.launch {
            if (_enWishlist.value == true) {
                repo.quitar(usuario, gameId)
                _enWishlist.value = false
            } else {
                val juego = WishlistJuego(
                    usuario = usuario,
                    gameId = gameId,
                    titulo = datos.info.title,
                    thumb = datos.info.thumb.orEmpty()
                )
                repo.guardar(juego)
                _enWishlist.value = true
            }
        }
    }

    // Si falla la lista de tiendas usamos un mapa vacio (se ve el numero de tienda)
    private suspend fun nombresDeTiendas(): Map<String, String> {
        return try {
            repo.tiendas().associate { it.storeID to it.storeName }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emptyMap()
        }
    }
}
