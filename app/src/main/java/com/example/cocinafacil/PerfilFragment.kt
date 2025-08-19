package com.example.cocinafacil

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment

class PerfilFragment : Fragment() {

    private lateinit var txtNombre: TextView
    private lateinit var txtCorreo: TextView
    private lateinit var btnCerrarSesion: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_perfil, container, false)

        txtNombre = view.findViewById(R.id.txtNombrePerfil)
        txtCorreo = view.findViewById(R.id.txtCorreoPerfil)
        btnCerrarSesion = view.findViewById(R.id.btnCerrarSesion)

        // Simulación de datos guardados
        val prefs = requireContext().getSharedPreferences("datos_usuario", Context.MODE_PRIVATE)
        val correo = prefs.getString("correo", "correo@ejemplo.com")
        val nombre = prefs.getString("nombre", "Usuario Invitado")

        txtNombre.text = nombre
        txtCorreo.text = correo

        btnCerrarSesion.setOnClickListener {
            prefs.edit().clear().apply()
            val intent = Intent(requireContext(), LoginActivity::class.java)
            startActivity(intent)
            requireActivity().finish()
        }

        return view
    }
}
