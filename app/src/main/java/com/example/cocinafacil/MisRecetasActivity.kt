package com.example.cocinafacil

import android.content.Context
import android.content.DialogInterface
import android.os.Bundle
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MisRecetasActivity : AppCompatActivity(), EliminarRecetaListener {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adaptador: RecetaAdapter
    private var recetasUsuario = mutableListOf<Receta>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mis_recetas)

        val btnVolver = findViewById<ImageButton>(R.id.btnVolver)
        btnVolver.setOnClickListener {
            finish()
        }

        recyclerView = findViewById(R.id.recyclerMisRecetas)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adaptador = RecetaAdapter(this, recetasUsuario, modo = "editar")
        recyclerView.adapter = adaptador

        cargarRecetasDelUsuario()
    }

    private fun cargarRecetasDelUsuario() {
        val correoUsuario = FirebaseAuth.getInstance().currentUser?.email
            ?: getSharedPreferences("datos_usuario", Context.MODE_PRIVATE).getString("correo", "") ?: ""

        FirebaseFirestore.getInstance().collection("recetas")
            .whereEqualTo("correoAutor", correoUsuario)
            .get()
            .addOnSuccessListener { result ->
                recetasUsuario = result.mapNotNull { doc ->
                    try {
                        doc.toObject(RecetaRemota::class.java).toReceta()
                    } catch (e: Exception) {
                        e.printStackTrace()
                        null
                    }
                }.toMutableList()
                adaptador.actualizarLista(recetasUsuario)
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error al cargar tus recetas", Toast.LENGTH_SHORT).show()
            }
    }

    override fun eliminarRecetaDesdeAdapter(receta: Receta) {
        AlertDialog.Builder(this)
            .setTitle("¿Eliminar receta?")
            .setMessage("¿Estás seguro de que deseas eliminar esta receta?")
            .setPositiveButton("Sí") { _: DialogInterface, _: Int ->
                eliminarRecetaDeFirestore(receta)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun eliminarRecetaDeFirestore(receta: Receta) {
        val firestore = FirebaseFirestore.getInstance()
        val recetasRef = firestore.collection("recetas")

        // Buscar la receta por su nombre y correo
        recetasRef
            .whereEqualTo("nombre", receta.nombre)
            .whereEqualTo("correoAutor", receta.correoAutor)
            .get()
            .addOnSuccessListener { result ->
                for (document in result) {
                    recetasRef.document(document.id).delete()
                }

                recetasUsuario.remove(receta)
                adaptador.actualizarLista(recetasUsuario)
                Toast.makeText(this, "Receta eliminada", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error al eliminar receta", Toast.LENGTH_SHORT).show()
            }
    }
}
