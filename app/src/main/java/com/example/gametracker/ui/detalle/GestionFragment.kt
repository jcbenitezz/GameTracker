package com.example.gametracker.ui.detalle

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.gametracker.R
import com.example.gametracker.databinding.FragmentGestionBinding

// Pestana 3: anadir o eliminar el juego de la wishlist (Room)
class GestionFragment : Fragment(R.layout.fragment_gestion) {

    private var _binding: FragmentGestionBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DetalleViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentGestionBinding.bind(view)

        binding.btnAccion.setOnClickListener { viewModel.alternarWishlist() }

        // El boton cambia de texto y de color en cuanto cambia el estado
        viewModel.enWishlist.observe(viewLifecycleOwner) { guardado ->
            if (guardado) {
                binding.tvEstado.text = "Este juego está en tu wishlist"
                binding.btnAccion.text = "Eliminar de la wishlist"
                binding.btnAccion.setBackgroundResource(R.drawable.bg_button_secondary)
            } else {
                binding.tvEstado.text = "Este juego no está en tu wishlist"
                binding.btnAccion.text = "Añadir a la wishlist"
                binding.btnAccion.setBackgroundResource(R.drawable.bg_button_primary)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
