package com.example.gametracker.ui.wishlist

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.gametracker.Extras
import com.example.gametracker.ui.detalle.DetalleActivity
import com.example.gametracker.databinding.ActivityWishlistBinding

// Pantalla 4: lista de deseos guardada en Room
class WishlistActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWishlistBinding

    private val viewModel: WishlistViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWishlistBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val usuario = intent.getStringExtra(Extras.USUARIO)
        if (usuario == null) {
            finish()
            return
        }
        viewModel.iniciar(usuario)

        binding.tvVolver.setOnClickListener { finish() }

        // Al pulsar un juego abrimos su detalle
        val adapter = WishlistAdapter { juego ->
            val intent = Intent(this, DetalleActivity::class.java)
            intent.putExtra(Extras.USUARIO, usuario)
            intent.putExtra(Extras.GAME_ID, juego.gameId)
            startActivity(intent)
        }
        binding.rvWishlist.layoutManager = LinearLayoutManager(this)
        binding.rvWishlist.adapter = adapter

        // Deslizar una celda a izquierda o derecha la borra
        val deslizar = object : ItemTouchHelper.SimpleCallback(
            0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val posicion = viewHolder.bindingAdapterPosition
                if (posicion == RecyclerView.NO_POSITION) return
                viewModel.eliminar(adapter.obtener(posicion))
            }
        }
        ItemTouchHelper(deslizar).attachToRecyclerView(binding.rvWishlist)

        // Buscador local en tiempo real
        binding.etBuscar.doAfterTextChanged { texto ->
            viewModel.filtrar(texto?.toString().orEmpty())
        }

        // Cuando cambia la lista: si esta vacia se oculta y sale el texto
        viewModel.juegos.observe(this) { lista ->
            adapter.actualizar(lista)
            if (lista.isEmpty()) {
                binding.rvWishlist.visibility = View.GONE
                binding.tvEstado.visibility = View.VISIBLE
                binding.tvEstado.text = if (binding.etBuscar.text.isNullOrBlank()) {
                    "La lista de deseos está vacía"
                } else {
                    "No hay juegos con ese nombre"
                }
            } else {
                binding.rvWishlist.visibility = View.VISIBLE
                binding.tvEstado.visibility = View.GONE
            }
        }
    }

    // Al volver del detalle puede haber cambiado la lista
    override fun onResume() {
        super.onResume()
        viewModel.cargar()
    }
}
