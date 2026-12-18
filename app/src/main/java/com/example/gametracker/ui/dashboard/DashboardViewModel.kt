package com.example.gametracker.ui.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.gametracker.data.GameRepository
import com.example.gametracker.data.local.AppDatabase
import kotlinx.coroutines.launch

// ViewModel del dashboard: obtiene cuantos juegos hay en la wishlist
class DashboardViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = GameRepository(AppDatabase.obtener(app))

    private val _total = MutableLiveData<Int>()
    val total: LiveData<Int> = _total

    // Consulta a Room en una corrutina
    fun cargarTotal(usuario: String) {
        viewModelScope.launch {
            _total.value = repo.contarWishlist(usuario)
        }
    }
}
