package com.example.gametracker.ui.login

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.gametracker.data.GameRepository
import com.example.gametracker.data.local.AppDatabase
import kotlinx.coroutines.launch

// Estados posibles de la pantalla de login
sealed class LoginEstado {
    object Reposo : LoginEstado()
    object CampoVacio : LoginEstado()
    data class Entrar(val nombre: String) : LoginEstado()
    data class PedirConfirmacion(val nombre: String) : LoginEstado()
}

// ViewModel del login: decide que hacer segun el nombre escrito
class LoginViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = GameRepository(AppDatabase.obtener(app))

    private val _estado = MutableLiveData<LoginEstado>(LoginEstado.Reposo)
    val estado: LiveData<LoginEstado> = _estado

    // Se llama al pulsar el boton
    fun iniciarSesion(texto: String) {
        val nombre = texto.trim()
        if (nombre.isEmpty()) {
            _estado.value = LoginEstado.CampoVacio
            return
        }
        // La consulta a Room se hace en una corrutina
        viewModelScope.launch {
            val usuario = repo.buscarUsuario(nombre)
            if (usuario != null) {
                _estado.value = LoginEstado.Entrar(nombre)
            } else {
                _estado.value = LoginEstado.PedirConfirmacion(nombre)
            }
        }
    }

    // Se llama si el usuario acepta crear el perfil
    fun crearPerfil(nombre: String) {
        viewModelScope.launch {
            repo.crearUsuario(nombre)
            _estado.value = LoginEstado.Entrar(nombre)
        }
    }

    // La pantalla avisa de que ya ha gestionado el estado
    fun estadoGestionado() {
        _estado.value = LoginEstado.Reposo
    }
}
