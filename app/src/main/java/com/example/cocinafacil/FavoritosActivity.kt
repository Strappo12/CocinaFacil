package com.example.cocinafacil

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class FavoritosActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adaptador: RecetaAdapter
    private lateinit var textoVacio: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_favoritos)

        recyclerView = findViewById(R.id.recyclerMisRecetas)
        textoVacio = findViewById(R.id.textoVacio)
        recyclerView.layoutManager = LinearLayoutManager(this)

        findViewById<ImageButton>(R.id.btnVolver).setOnClickListener {
            finish()
        }

        obtenerFavoritosDesdeFirestore()
    }

    private fun obtenerFavoritosDesdeFirestore() {
        val usuario = FirebaseAuth.getInstance().currentUser
        val correo = usuario?.email ?: return

        val firestore = FirebaseFirestore.getInstance()
        val favoritosRef = firestore.collection("favoritos")

        favoritosRef.whereEqualTo("correo", correo)
            .get()
            .addOnSuccessListener { snapshot ->
                val recetasFavoritas = snapshot.documents.mapNotNull { doc ->
                    try {
                        doc.toObject(RecetaRemota::class.java)?.toReceta()
                    } catch (e: Exception) {
                        e.printStackTrace()
                        null
                    }
                }

                adaptador = RecetaAdapter(this, recetasFavoritas)
                recyclerView.adapter = adaptador

                if (recetasFavoritas.isEmpty()) {
                    textoVacio.visibility = View.VISIBLE
                    recyclerView.visibility = View.GONE
                } else {
                    textoVacio.visibility = View.GONE
                    recyclerView.visibility = View.VISIBLE
                }
            }
    }
}
