package com.example.gametracker.ui.login

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.gametracker.Extras
import com.example.gametracker.ui.dashboard.DashboardActivity
import com.example.gametracker.databinding.ActivityLoginBinding

// Pantalla 1: solo pinta la pantalla. La logica esta en LoginViewModel
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    private val viewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnEntrar.setOnClickListener {
            viewModel.iniciarSesion(binding.etNombre.text.toString())
        }

        // Reaccionamos a lo que decide el ViewModel
        viewModel.estado.observe(this) { estado ->
            when (estado) {
                is LoginEstado.CampoVacio -> {
                    Toast.makeText(this, "Escribe un nombre de usuario", Toast.LENGTH_SHORT).show()
                    viewModel.estadoGestionado()
                }
                is LoginEstado.PedirConfirmacion -> {
                    mostrarDialogo(estado.nombre)
                    viewModel.estadoGestionado()
                }
                is LoginEstado.Entrar -> {
                    abrirDashboard(estado.nombre)
                    viewModel.estadoGestionado()
                }
                is LoginEstado.Reposo -> Unit
            }
        }
    }

    // Ventana para confirmar la creacion del perfil
    private fun mostrarDialogo(nombre: String) {
        AlertDialog.Builder(this)
            .setTitle("Crear perfil")
            .setMessage("El usuario \"$nombre\" no existe. ¿Quieres crearlo?")
            .setPositiveButton("Crear") { _, _ -> viewModel.crearPerfil(nombre) }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun abrirDashboard(nombre: String) {
        val intent = Intent(this, DashboardActivity::class.java)
        intent.putExtra(Extras.USUARIO, nombre)
        startActivity(intent)
        finish()
    }
}
