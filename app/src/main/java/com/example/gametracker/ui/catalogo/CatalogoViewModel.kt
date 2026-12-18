package com.example.gametracker.ui.catalogo

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.gametracker.data.GameRepository
import com.example.gametracker.data.local.AppDatabase
import com.example.gametracker.data.remote.Oferta
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ViewModel del catalogo: pide las paginas a la API y guarda la lista
class CatalogoViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = GameRepository(AppDatabase.obtener(app))

    // Cuantos juegos pedimos cada vez
    private val tamanoPagina = 20

    // ---- Datos que observa la pantalla ----
    private val _juegos = MutableLiveData<List<Oferta>>(emptyList())
    val juegos: LiveData<List<Oferta>> = _juegos

    // true mientras se carga la primera pagina (pantalla completa)
    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> = _cargando

    // true mientras se carga una pagina siguiente (abajo del todo)
    private val _cargandoMas = MutableLiveData(false)
    val cargandoMas: LiveData<Boolean> = _cargandoMas

    private val _error = MutableLiveData(false)
    val error: LiveData<Boolean> = _error

    private val _sinResultados = MutableLiveData(false)
    val sinResultados: LiveData<Boolean> = _sinResultados

    // ---- Control de la paginacion ----
    private var textoActual = ""
    private var paginaActual = 0
    private var ultimaPagina = false
    private var ocupado = false
    private var idCarga = 0
    private var jobCarga: Job? = null
    private var jobBusqueda: Job? = null

    init {
        cargarDesdeCero()
    }

    // Se llama cada vez que cambia el texto del buscador
    fun buscar(texto: String) {
        val nuevo = texto.trim()
        if (nuevo == textoActual) return
        textoActual = nuevo
        jobBusqueda?.cancel()
        jobBusqueda = viewModelScope.launch {
            delay(500) // esperamos a que termine de escribir
            cargarDesdeCero()
        }
    }

    // Se llama cuando el usuario llega casi al final de la lista
    fun cargarSiguiente() {
        if (ocupado || ultimaPagina || _error.value == true) return
        cargarPagina(esPrimera = false)
    }

    // Boton Reintentar
    fun reintentar() {
        if (_juegos.value.isNullOrEmpty()) {
            cargarDesdeCero()
        } else {
            cargarPagina(esPrimera = false)
        }
    }

    // Vacia la lista y pide la pagina 0
    private fun cargarDesdeCero() {
        jobCarga?.cancel()
        paginaActual = 0
        ultimaPagina = false
        _juegos.value = emptyList()
        cargarPagina(esPrimera = true)
    }

    // Pide una pagina a la API y la anade al final de la lista
    private fun cargarPagina(esPrimera: Boolean) {
        val miId = ++idCarga
        ocupado = true
        _error.value = false
        _sinResultados.value = false
        if (esPrimera) _cargando.value = true else _cargandoMas.value = true

        jobCarga = viewModelScope.launch {
            try {
                val nuevos = repo.ofertas(textoActual, paginaActual, tamanoPagina)
                // Si ya hay una busqueda mas nueva, ignoramos este resultado
                if (miId != idCarga) return@launch
                _juegos.value = _juegos.value.orEmpty() + nuevos
                // Si llegan menos juegos de los pedidos no hay mas paginas
                if (nuevos.size < tamanoPagina) ultimaPagina = true
                paginaActual++
                _sinResultados.value = _juegos.value.isNullOrEmpty()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Sin internet o fallo de la API: mostramos el error sin cerrar la app
                if (miId == idCarga) _error.value = true
            } finally {
                if (miId == idCarga) {
                    ocupado = false
                    _cargando.value = false
                    _cargandoMas.value = false
                }
            }
        }
    }
}
