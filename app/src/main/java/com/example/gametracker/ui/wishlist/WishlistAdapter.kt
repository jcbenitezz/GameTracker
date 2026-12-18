package com.example.gametracker.ui.wishlist

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.gametracker.data.local.WishlistJuego
import com.example.gametracker.databinding.ItemWishlistBinding

// Adapter de la wishlist: imagen y titulo de cada juego
class WishlistAdapter(
    private val alPulsar: (WishlistJuego) -> Unit
) : RecyclerView.Adapter<WishlistAdapter.WishlistViewHolder>() {

    private var lista: List<WishlistJuego> = emptyList()

    fun actualizar(nueva: List<WishlistJuego>) {
        lista = nueva
        notifyDataSetChanged()
    }

    // Devuelve el juego de una posicion (lo usa el deslizar para borrar)
    fun obtener(posicion: Int): WishlistJuego = lista[posicion]

    class WishlistViewHolder(val binding: ItemWishlistBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WishlistViewHolder {
        val binding = ItemWishlistBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return WishlistViewHolder(binding)
    }

    override fun onBindViewHolder(holder: WishlistViewHolder, position: Int) {
        val juego = lista[position]
        holder.binding.tvTitulo.text = juego.titulo
        holder.binding.ivPortada.load(juego.thumb) { crossfade(true) }
        holder.binding.root.setOnClickListener { alPulsar(juego) }
    }

    override fun getItemCount(): Int = lista.size
}
