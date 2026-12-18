package com.example.gametracker.ui.detalle

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.gametracker.R
import com.example.gametracker.databinding.FragmentOfertasBinding

// Pestana 2: tiendas que venden el juego, con precio y descuento (datos de la API)
class OfertasFragment : Fragment(R.layout.fragment_ofertas) {

    private var _binding: FragmentOfertasBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DetalleViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentOfertasBinding.bind(view)

        val adapter = OfertasAdapter()
        binding.rvOfertas.layoutManager = LinearLayoutManager(requireContext())
        binding.rvOfertas.adapter = adapter

        viewModel.ofertas.observe(viewLifecycleOwner) { lista ->
            adapter.actualizar(lista)
            binding.tvSinOfertas.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
