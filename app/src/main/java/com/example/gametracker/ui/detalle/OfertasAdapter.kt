package com.example.gametracker.ui.detalle

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.gametracker.databinding.ItemOfertaBinding

// Adapter de la pestana Ofertas: una fila por tienda
class OfertasAdapter : RecyclerView.Adapter<OfertasAdapter.OfertaViewHolder>() {

    private var lista: List<OfertaMostrada> = emptyList()

    fun actualizar(nueva: List<OfertaMostrada>) {
        lista = nueva
        notifyDataSetChanged()
    }

    class OfertaViewHolder(val binding: ItemOfertaBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OfertaViewHolder {
        val binding = ItemOfertaBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return OfertaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OfertaViewHolder, position: Int) {
        val oferta = lista[position]
        holder.binding.tvTienda.text = oferta.tienda
        holder.binding.tvPrecio.text = oferta.precio
        holder.binding.tvDescuento.text = oferta.descuento
    }

    override fun getItemCount(): Int = lista.size
}
