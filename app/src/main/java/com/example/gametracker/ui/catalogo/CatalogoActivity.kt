package com.example.gametracker.ui.catalogo

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.gametracker.Extras
import com.example.gametracker.ui.detalle.DetalleActivity
import com.google.android.material.snackbar.Snackbar
import com.example.gametracker.databinding.ActivityCatalogoBinding

// Pantalla 3: catalogo de ofertas. Solo muestra lo que le dice el ViewModel
class CatalogoActivity : AppCompatActivity() {


    private lateinit var binding: ActivityCatalogoBinding

    private val viewModel: CatalogoViewModel by viewModels()
    private lateinit var adapter: CatalogoAdapter
    private var snackbarError: Snackbar? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCatalogoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val usuario = intent.getStringExtra(Extras.USUARIO)
        if (usuario == null) {
            finish()
            return
        }

        // RecyclerView con su adapter. Al pulsar un juego abrimos el detalle
        adapter = CatalogoAdapter { oferta ->
            val intent = Intent(this, DetalleActivity::class.java)
            intent.putExtra(Extras.USUARIO, usuario)
            intent.putExtra(Extras.GAME_ID, oferta.gameID)
            startActivity(intent)
        }
        val layoutManager = LinearLayoutManager(this)
        binding.rvCatalogo.layoutManager = layoutManager
        binding.rvCatalogo.adapter = adapter

        // Cuando llegamos casi al final del scroll pedimos la siguiente pagina
        binding.rvCatalogo.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy <= 0) return
                val ultimoVisible = layoutManager.findLastVisibleItemPosition()
                if (ultimoVisible >= adapter.itemCount - 2) {
                    viewModel.cargarSiguiente()
                }
            }
        })

        // Buscador: avisa al ViewModel cada vez que cambia el texto
        binding.etBuscar.doAfterTextChanged { texto ->
            viewModel.buscar(texto?.toString().orEmpty())
        }
        binding.btnReintentar.setOnClickListener { viewModel.reintentar() }

        // ---- Observamos los datos del ViewModel ----
        viewModel.juegos.observe(this) { lista ->
            adapter.actualizar(lista)
        }

        viewModel.cargando.observe(this) { cargando ->
            binding.progress.visibility = if (cargando) View.VISIBLE else View.GONE
            // Mientras carga se bloquean los toques en la pantalla
            if (cargando) {
                window.setFlags(
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                )
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
            }
        }

        viewModel.cargandoMas.observe(this) { cargandoMas ->
            binding.progressMas.visibility = if (cargandoMas) View.VISIBLE else View.GONE
        }

        viewModel.sinResultados.observe(this) { vacio ->
            binding.tvVacio.visibility = if (vacio) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(this) { hayError ->
            if (!hayError) {
                binding.layoutError.visibility = View.GONE
                snackbarError?.dismiss()
                return@observe
            }
            if (adapter.itemCount == 0) {
                // Primera carga fallida: pantalla de error con boton Reintentar
                binding.layoutError.visibility = View.VISIBLE
            } else {
                // Fallo al pedir mas paginas: aviso abajo con boton Reintentar
                snackbarError = Snackbar
                    .make(binding.rvCatalogo, "No se pudo cargar mas juegos", Snackbar.LENGTH_INDEFINITE)
                    .setAction("Reintentar") { viewModel.reintentar() }
                snackbarError?.show()
            }
        }
    }
}
