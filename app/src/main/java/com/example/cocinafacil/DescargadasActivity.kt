package com.example.cocinafacil

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class DescargadasActivity : AppCompatActivity(), EliminarRecetaListener {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adaptador: RecetaAdapter
    private lateinit var textoVacio: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_descargadas)

        recyclerView = findViewById(R.id.recyclerMisRecetas)
        textoVacio = findViewById(R.id.textoVacio)
        recyclerView.layoutManager = LinearLayoutManager(this)

        findViewById<ImageButton>(R.id.btnVolver).setOnClickListener {
            finish()
        }

        val usuario = FirebaseAuth.getInstance().currentUser
        if (usuario == null) {
            textoVacio.text = "Debes iniciar sesión para ver tus recetas descargadas"
            textoVacio.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
            return
        }

        val correo = usuario.email ?: return

        // 🔥 Leer descargas desde Firestore
        FirebaseFirestore.getInstance()
            .collection("descargas")
            .whereEqualTo("correo", correo)
            .get()
            .addOnSuccessListener { documentos ->
                val recetasDescargadas = documentos.map { doc ->
                    Receta(
                        nombre = doc.getString("nombre") ?: "",
                        categoria = doc.getString("categoria") ?: "",
                        imagenes = doc.get("imagenes") as? List<String> ?: emptyList(),
                        ingredientes = doc.getString("ingredientes") ?: "",
                        pasos = doc.getString("pasos") ?: "",
                        videoUrl = doc.getString("videoUrl") ?: null,
                        descargada = true
                    )
                }

                adaptador = RecetaAdapter(this@DescargadasActivity, recetasDescargadas)
                recyclerView.adapter = adaptador

                if (recetasDescargadas.isEmpty()) {
                    textoVacio.visibility = View.VISIBLE
                    recyclerView.visibility = View.GONE
                } else {
                    textoVacio.visibility = View.GONE
                    recyclerView.visibility = View.VISIBLE
                }
            }
            .addOnFailureListener {
                textoVacio.text = "Error al cargar las recetas"
                textoVacio.visibility = View.VISIBLE
                recyclerView.visibility = View.GONE
            }
    }

    private fun cargarRecetasDescargadas() {
        val usuario = FirebaseAuth.getInstance().currentUser ?: return
        val correo = usuario.email ?: return

        FirebaseFirestore.getInstance()
            .collection("descargas")
            .whereEqualTo("correo", correo)
            .get()
            .addOnSuccessListener { documentos ->
                val recetasDescargadas = documentos.map { doc ->
                    Receta(
                        nombre = doc.getString("nombre") ?: "",
                        categoria = doc.getString("categoria") ?: "",
                        imagenes = doc.get("imagenes") as? List<String> ?: emptyList(),
                        ingredientes = doc.getString("ingredientes") ?: "",
                        pasos = doc.getString("pasos") ?: "",
                        videoUrl = doc.getString("videoUrl"),
                        descargada = true
                    )
                }

                adaptador.actualizarLista(recetasDescargadas)

                if (recetasDescargadas.isEmpty()) {
                    textoVacio.visibility = View.VISIBLE
                    recyclerView.visibility = View.GONE
                } else {
                    textoVacio.visibility = View.GONE
                    recyclerView.visibility = View.VISIBLE
                }
            }
    }

    override fun eliminarRecetaDesdeAdapter(receta: Receta) {
        val usuario = FirebaseAuth.getInstance().currentUser ?: return
        val correo = usuario.email ?: return
        val docId = "${correo}_${receta.nombre}"

        FirebaseFirestore.getInstance().collection("descargas").document(docId)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Receta eliminada de descargas", Toast.LENGTH_SHORT).show()
                cargarRecetasDescargadas()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error al eliminar", Toast.LENGTH_SHORT).show()
            }
    }
}
