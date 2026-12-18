package com.example.gametracker.ui.catalogo

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.gametracker.Formato
import com.example.gametracker.data.remote.Oferta
import com.example.gametracker.databinding.ItemCatalogoBinding

// Adapter del catalogo: pinta cada juego con el layout item_catalogo
class CatalogoAdapter(

    private val alPulsar: (Oferta) -> Unit
) : RecyclerView.Adapter<CatalogoAdapter.CatalogoViewHolder>() {

    private var lista: List<Oferta> = emptyList()

    fun actualizar(nueva: List<Oferta>) {
        lista = nueva
        notifyDataSetChanged()
    }

    // Guarda las vistas de una celda
    class CatalogoViewHolder(val binding: ItemCatalogoBinding) :
            RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CatalogoViewHolder {
        val binding = ItemCatalogoBinding.inflate(
            LayoutInflater.from(parent.context), parent, false)
        return CatalogoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CatalogoViewHolder, position: Int) {
        val oferta = lista[position]
        val binding = holder.binding

        binding.ivPortada.load(oferta.thumb) { crossfade(true) }
        binding.tvTitulo.text = oferta.title
        binding.tvPrecioRebajado.text = Formato.precio(oferta.salePrice)

        // El precio original va tachado y solo se ve si hay rebaja
        binding.tvPrecioOriginal.text = Formato.precio(oferta.normalPrice)
        binding.tvPrecioOriginal.paintFlags =
            binding.tvPrecioOriginal.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        binding.tvPrecioOriginal.visibility =
            if (oferta.normalPrice == oferta.salePrice) View.GONE else View.VISIBLE

        binding.root.setOnClickListener { alPulsar(oferta) }
    }

    override fun getItemCount(): Int = lista.size
}
