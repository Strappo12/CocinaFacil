package com.example.cocinafacil

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.bumptech.glide.Glide

class PerfilActivity : AppCompatActivity() {

    private lateinit var prefs: android.content.SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_perfil)

        // Inicializar views
        val txtNombre = findViewById<TextView>(R.id.txtNombrePerfil)
        val btnEditarNombre = findViewById<ImageButton>(R.id.btnEditarNombre)
        val txtCorreo = findViewById<TextView>(R.id.txtCorreoPerfil)
        val txtFrase = findViewById<TextView>(R.id.txtFrase)
        val btnEditarFrase = findViewById<ImageButton>(R.id.btnEditarFrase)
        val txtMiembroDesde = findViewById<TextView>(R.id.txtMiembroDesde)
        val contadorRecetas = findViewById<TextView>(R.id.contadorRecetas)
        val contadorFavoritos = findViewById<TextView>(R.id.contadorFavoritos)
        val btnVolver = findViewById<ImageButton>(R.id.btnVolver)
        val fotoPerfil = findViewById<ImageView>(R.id.fotoPerfil)

        // SharedPreferences
        // SharedPreferences
        prefs = getSharedPreferences("datos_usuario", Context.MODE_PRIVATE)
        val correoUsuario = FirebaseAuth.getInstance().currentUser?.email

        if (!correoUsuario.isNullOrEmpty()) {
            val firestore = FirebaseFirestore.getInstance()
            firestore.collection("usuarios").document(correoUsuario)
                .get()
                .addOnSuccessListener { doc ->
                    val fraseFirestore = doc.getString("frase") ?: "Agrega una frase personal"
                    txtFrase.text = fraseFirestore

                    // También la guardamos en SharedPreferences por si acaso
                    prefs.edit().putString("frase_personal", fraseFirestore).apply()
                }
        } else {
            val fraseLocal = prefs.getString("frase_personal", "Agrega una frase personal")
            txtFrase.text = fraseLocal
        }

        val usuario = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser


        txtCorreo.text = correoUsuario ?: "correo no disponible"

        if (!correoUsuario.isNullOrEmpty()) {
            val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
            firestore.collection("usuarios").document(correoUsuario)
                .get()
                .addOnSuccessListener { doc ->
                    val fraseFirestore = doc.getString("frase")
                    if (!fraseFirestore.isNullOrEmpty()) {
                        txtFrase.text = fraseFirestore
                        prefs.edit().putString("frase_personal", fraseFirestore).apply()
                    }

                    val urlFoto = doc.getString("fotoPerfil")
                    if (!urlFoto.isNullOrEmpty()) {
                        com.bumptech.glide.Glide.with(this)
                            .load(urlFoto)
                            .into(fotoPerfil)
                    }

                    // Si no hay displayName, usar nombre desde Firestore
                    if (usuario?.displayName.isNullOrEmpty()) {
                        val nombreFirestore = doc.getString("nombre") ?: "Usuario"
                        txtNombre.text = nombreFirestore
                        prefs.edit().putString("nombre", nombreFirestore).apply()
                    }
                }
        }
        if (!usuario?.displayName.isNullOrEmpty()) {
            txtNombre.text = usuario.displayName
            // Guardar también en SharedPreferences
            prefs.edit().putString("nombre", usuario.displayName).apply()
        } else if (!correoUsuario.isNullOrEmpty()) {
            val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
            firestore.collection("usuarios").document(correoUsuario)
                .get()
                .addOnSuccessListener { doc ->
                    val nombreFirestore = doc.getString("nombre") ?: "Usuario"
                    txtNombre.text = nombreFirestore

                    // Guardar también en SharedPreferences
                    prefs.edit().putString("nombre", nombreFirestore).apply()
                }
        }

        // Fecha de registro
        val fechaRegistro = obtenerORegistrarFecha()
        txtMiembroDesde.text = "Miembro desde $fechaRegistro"

        val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()

// Contador de recetas creadas
        val userCorreo = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.email

        userCorreo?.let {
            firestore.collection("recetas")
                .whereEqualTo("correoAutor", it)
                .get()
                .addOnSuccessListener { docs ->
                    val total = docs.size()
                    contadorRecetas.text = "Recetas creadas: $total"
                }
        }

// Contador de recetas favoritas
        userCorreo?.let {
            firestore.collection("favoritos")
                .whereEqualTo("correo", it)
                .get()
                .addOnSuccessListener { docs ->
                    val total = docs.size()
                    contadorFavoritos.text = "Favoritas: $total"
                }
        }

        // Acciones
        btnEditarFrase.setOnClickListener {
            mostrarDialogoEditarFrase(txtFrase)
        }

        btnEditarNombre.setOnClickListener {
            val editText = EditText(this)
            editText.setText(txtNombre.text.toString())

            AlertDialog.Builder(this)
                .setTitle("Editar nombre")
                .setView(editText)
                .setPositiveButton("Guardar") { _, _ ->
                    val nuevoNombre = editText.text.toString().trim()
                    if (nuevoNombre.isNotEmpty()) {
                        txtNombre.text = nuevoNombre
                        prefs.edit().putString("nombre", nuevoNombre).apply()

                        val usuario = FirebaseAuth.getInstance().currentUser
                        val correoUsuario = usuario?.email

                        // Actualizar en Firestore
                        if (!correoUsuario.isNullOrEmpty()) {
                            FirebaseFirestore.getInstance()
                                .collection("usuarios")
                                .document(correoUsuario)
                                .update("nombre", nuevoNombre)
                        }

                        // Actualizar en FirebaseAuth (displayName)
                        val profileUpdates = com.google.firebase.auth.UserProfileChangeRequest.Builder()
                            .setDisplayName(nuevoNombre)
                            .build()

                        usuario?.updateProfile(profileUpdates)
                    }
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }

        btnVolver.setOnClickListener {
            finish()
            overridePendingTransition(R.anim.fade_out, R.anim.fade_in)
        }

        fotoPerfil.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            startActivityForResult(intent, 101)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 101 && resultCode == RESULT_OK && data != null) {
            val imageUri = data.data ?: return
            val usuario = FirebaseAuth.getInstance().currentUser
            val correo = usuario?.email ?: return

            val storageRef = FirebaseStorage.getInstance().reference
            val ruta = storageRef.child("fotos_perfil/$correo.jpg")

            ruta.putFile(imageUri)
                .addOnSuccessListener {
                    ruta.downloadUrl.addOnSuccessListener { url ->
                        val urlString = url.toString()

                        // Guardar en Firestore
                        FirebaseFirestore.getInstance()
                            .collection("usuarios")
                            .document(correo)
                            .update("fotoPerfil", urlString)

                        // Mostrar imagen en el perfil
                        val imageView = findViewById<ImageView>(R.id.fotoPerfil)
                        Glide.with(this).load(urlString).into(imageView)

                        Toast.makeText(this, "Foto actualizada", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Error al subir imagen", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun mostrarDialogoEditarFrase(txtFrase: TextView) {
        val view = layoutInflater.inflate(R.layout.dialog_editar_frase, null)
        val editFrase = view.findViewById<EditText>(R.id.editFrase)
        editFrase.setText(txtFrase.text.toString())

        AlertDialog.Builder(this)
            .setTitle("Editar frase personal")
            .setView(view)
            .setPositiveButton("Guardar") { _, _ ->
                val nuevaFrase = editFrase.text.toString().trim()
                txtFrase.text = nuevaFrase
                prefs.edit().putString("frase_personal", nuevaFrase).apply()

                val correo = FirebaseAuth.getInstance().currentUser?.email
                if (!correo.isNullOrEmpty()) {
                    val data = hashMapOf("frase" to nuevaFrase)

                    FirebaseFirestore.getInstance()
                        .collection("usuarios")
                        .document(correo)
                        .set(data, com.google.firebase.firestore.SetOptions.merge())
                        .addOnSuccessListener {
                            Toast.makeText(this, "Frase guardada correctamente", Toast.LENGTH_SHORT).show()
                        }
                        .addOnFailureListener {
                            Toast.makeText(this, "Error al guardar la frase", Toast.LENGTH_SHORT).show()
                        }

                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun obtenerORegistrarFecha(): String {
        val fechaGuardada = prefs.getString("fechaRegistro", null)
        return if (fechaGuardada != null) {
            fechaGuardada
        } else {
            val fechaActual = SimpleDateFormat("MMMM yyyy", Locale("es", "ES")).format(Date())
            prefs.edit().putString("fechaRegistro", fechaActual).apply()
            fechaActual
        }
    }
}

