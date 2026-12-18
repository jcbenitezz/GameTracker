package com.example.gametracker.ui.wishlist

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.gametracker.data.GameRepository
import com.example.gametracker.data.local.AppDatabase
import com.example.gametracker.data.local.WishlistJuego
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// ViewModel de la wishlist: lee y borra juegos en Room (sin internet)
class WishlistViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = GameRepository(AppDatabase.obtener(app))

    private val _juegos = MutableLiveData<List<WishlistJuego>>()
    val juegos: LiveData<List<WishlistJuego>> = _juegos

    private var usuario = ""
    private var texto = ""
    private var jobCarga: Job? = null

    // Guarda el usuario activo
    fun iniciar(nombre: String) {
        usuario = nombre
    }

    // Se llama al escribir en el buscador local
    fun filtrar(nuevoTexto: String) {
        texto = nuevoTexto.trim()
        cargar()
    }

    // Lee de Room los juegos de este usuario que coinciden con el texto
    fun cargar() {
        jobCarga?.cancel()
        jobCarga = viewModelScope.launch {
            _juegos.value = repo.listarWishlist(usuario, texto)
        }
    }

    // Borra un juego (se usa al deslizar la celda)
    fun eliminar(juego: WishlistJuego) {
        viewModelScope.launch {
            repo.quitar(juego.usuario, juego.gameId)
            cargar()
        }
    }
}
