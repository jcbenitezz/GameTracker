package com.example.gametracker.ui.dashboard

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.gametracker.Extras
import com.example.gametracker.databinding.ActivityDashboardBinding
import com.example.gametracker.ui.catalogo.CatalogoActivity
import com.example.gametracker.ui.wishlist.WishlistActivity

// Pantalla 2: menu principal con el saludo y el numero de juegos guardados
class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding

    private val viewModel: DashboardViewModel by viewModels()
    private lateinit var usuario: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Usuario que nos pasa la pantalla de login
        val nombre = intent.getStringExtra(Extras.USUARIO)
        if (nombre == null) {
            finish()
            return
        }
        usuario = nombre

        binding.tvSaludo.text = "Hola, $usuario"

        // Cuando el ViewModel tiene el numero, lo escribimos
        viewModel.total.observe(this) { total ->
            binding.tvTotal.text = "Juegos guardados: $total"
        }

        binding.btnCatalogo.setOnClickListener {
            abrir(CatalogoActivity::class.java)
        }
        binding.btnWishlist.setOnClickListener {
            abrir(WishlistActivity::class.java)
        }
    }

    // Cada vez que volvemos a esta pantalla se actualiza el numero
    override fun onResume() {
        super.onResume()
        viewModel.cargarTotal(usuario)
    }

    private fun abrir(destino: Class<*>) {
        val intent = Intent(this, destino)
        intent.putExtra(Extras.USUARIO, usuario)
        startActivity(intent)
    }
}
