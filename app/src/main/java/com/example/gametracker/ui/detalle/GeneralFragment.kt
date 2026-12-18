package com.example.gametracker.ui.detalle

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import coil.load
import com.example.gametracker.Formato
import com.example.gametracker.R
import com.example.gametracker.databinding.FragmentGeneralBinding

// Pestana 1: portada, titulo y precio minimo historico (datos de la API)
class GeneralFragment : Fragment(R.layout.fragment_general) {

    private var _binding: FragmentGeneralBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DetalleViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentGeneralBinding.bind(view)

        viewModel.detalle.observe(viewLifecycleOwner) { datos ->
            if (datos == null) return@observe
            binding.tvTitulo.text = datos.info.title
            binding.tvPrecioMinimo.text =
                "Precio mínimo histórico: " + Formato.precio(datos.cheapestPriceEver?.price)
            binding.ivPortada.load(datos.info.portada()) { crossfade(true) }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
