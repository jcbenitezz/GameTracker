package com.example.gametracker.ui.detalle

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.gametracker.Extras
import com.google.android.material.tabs.TabLayoutMediator
import com.example.gametracker.databinding.ActivityDetalleBinding

// Pantalla 5: detalle del juego con tres pestanas (ViewPager2 + TabLayout)
class DetalleActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetalleBinding

    private val viewModel: DetalleViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetalleBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val usuario = intent.getStringExtra(Extras.USUARIO)
        val gameId = intent.getStringExtra(Extras.GAME_ID)
        if (usuario == null || gameId == null) {
            finish()
            return
        }
        viewModel.iniciar(usuario, gameId)

        binding.tvVolver.setOnClickListener { finish() }
        binding.btnReintentar.setOnClickListener { viewModel.cargar() }

        // Conectamos las pestanas con el ViewPager2
        binding.viewPager.adapter = DetallePagerAdapter(this)
        val titulos = listOf("General", "Ofertas", "Gestión")
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, posicion ->
            tab.text = titulos[posicion]
        }.attach()

        // Muestra progreso, error o el contenido segun el estado
        fun actualizarVista() {
            val cargando = viewModel.cargando.value == true
            val error = viewModel.error.value == true
            binding.progress.visibility = if (cargando) View.VISIBLE else View.GONE
            binding.layoutError.visibility = if (error) View.VISIBLE else View.GONE
            binding.contenido.visibility = if (cargando || error) View.INVISIBLE else View.VISIBLE
        }
        viewModel.cargando.observe(this) { actualizarVista() }
        viewModel.error.observe(this) { actualizarVista() }
    }
}
