package com.example.cocinafacil

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.cocinafacil.databinding.FragmentLoginRegisterBinding
import com.google.firebase.auth.FirebaseAuth
import android.content.Intent
import com.example.cocinafacil.MainActivity
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore

class RegisterFragment : Fragment(R.layout.fragment_login_register) {

    private lateinit var binding: FragmentLoginRegisterBinding
    private lateinit var auth: FirebaseAuth

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentLoginRegisterBinding.bind(view)
        auth = FirebaseAuth.getInstance()

        binding.btnRegistro.setOnClickListener {
            val nombre = binding.inputNombre.text.toString().trim()
            val email = binding.inputEmailRegistro.text.toString().trim()
            val password = binding.inputPasswordRegistro.text.toString().trim()
            val confirmar = binding.inputConfirmarPassword.text.toString().trim()

            // Validaciones básicas
            if (nombre.isEmpty() || email.isEmpty() || password.isEmpty() || confirmar.isEmpty()) {
                Toast.makeText(context, "Por favor completa todos los campos.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmar) {
                Toast.makeText(context, "Las contraseñas no coinciden.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Registro con Firebase Auth
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val user = auth.currentUser
                        val profileUpdates = UserProfileChangeRequest.Builder()
                            .setDisplayName(nombre)
                            .build()

                        user?.updateProfile(profileUpdates)
                            ?.addOnCompleteListener { updateTask ->
                                if (updateTask.isSuccessful) {

                                    // 🔹 Guardar en Firestore
                                    FirebaseFirestore.getInstance()
                                        .collection("usuarios")
                                        .document(email)
                                        .set(mapOf("nombre" to nombre))

                                    // 🔹 Guardar local
                                    val prefs = requireActivity().getSharedPreferences("datos_usuario", 0)
                                    prefs.edit()
                                        .putString("correo", email)
                                        .putString("nombre", nombre)
                                        .putBoolean("modoInvitado", false)
                                        .apply()

                                    // 🔹 Ir a MainActivity
                                    startActivity(Intent(requireContext(), MainActivity::class.java))
                                    requireActivity().finish()
                                } else {
                                    Toast.makeText(context, "Error al guardar nombre", Toast.LENGTH_SHORT).show()
                                }
                            }
                    } else {
                        Toast.makeText(context, "Error: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                    }
                }
        }
    }
}
