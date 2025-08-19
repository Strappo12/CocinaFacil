package com.example.cocinafacil

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.*
import android.widget.ImageView
import android.widget.Toast
import android.widget.ViewFlipper
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.firebase.firestore.FirebaseFirestore
import androidx.viewpager2.widget.ViewPager2
import com.tbuonomo.viewpagerdotsindicator.DotsIndicator

class ParaTiFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: RecetaAdapter
    private lateinit var headerView: View

    private lateinit var viewFlipper: ViewFlipper


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val rootView = inflater.inflate(R.layout.fragment_para_ti, container, false)

        // 🔁 Ahora headerView es una variable global (ya no uses "val")
        headerView = inflater.inflate(R.layout.item_carrusel, container, false)

        val viewPager = headerView.findViewById<ViewPager2>(R.id.viewPagerCarrusel)
        val dotsIndicator = headerView.findViewById<DotsIndicator>(R.id.dotsIndicator)

        recyclerView = rootView.findViewById(R.id.recetasRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        adapter = RecetaAdapter(requireContext(), emptyList(), headerView)
        recyclerView.adapter = adapter

        cargarRecetasDesdeFirestore()

        return rootView
    }

    override fun onResume() {
        super.onResume()
        cargarRecetasDesdeFirestore()
    }

    private fun cargarRecetasDesdeFirestore() {
        FirebaseFirestore.getInstance().collection("recetas")
            .get()
            .addOnSuccessListener { result ->
                Log.d("RecetasDebug", "Documentos obtenidos: ${result.size()}")

                val recetas = result.mapNotNull { doc ->
                    try {
                        doc.toObject(RecetaRemota::class.java).toReceta()
                    } catch (e: Exception) {
                        e.printStackTrace()
                        Log.e("RecetasDebug", "Error al convertir receta ${doc.id}: ${e.message}")
                        null
                    }
                }
                adapter.actualizarLista(recetas)
                cargarCarrusel(recetas)
            }
            .addOnFailureListener {
                Toast.makeText(context, "Error al cargar recetas", Toast.LENGTH_SHORT).show()
                Log.e("RecetasDebug", "Error al obtener documentos", it)
            }
    }

    private fun cargarCarrusel(recetas: List<Receta>) {
        val destacadas = recetas.shuffled().take(6)

        val viewPager = headerView.findViewById<ViewPager2>(R.id.viewPagerCarrusel)
        val dotsIndicator = headerView.findViewById<DotsIndicator>(R.id.dotsIndicator)

        // Extrae solo la primera imagen de cada receta destacada
        val imagenes = destacadas.mapNotNull { it.imagenes.firstOrNull() }

        val adapter = CarruselImagenAdapter(imagenes) { index ->
            val receta = destacadas[index] // ⬅ importante: misma posición

            val intent = Intent(requireContext(), DetalleRecetaActivity::class.java)
            intent.putExtra("nombre", receta.nombre)
            intent.putExtra("categoria", receta.categoria)
            intent.putExtra("ingredientes", receta.ingredientes)
            intent.putExtra("pasos", receta.pasos)
            intent.putStringArrayListExtra("imagenes", ArrayList(receta.imagenes))
            intent.putExtra("videoUrl", receta.videoUrl)
            intent.putExtra("calificacion", receta.calificacion)
            intent.putExtra("numeroCalificaciones", receta.numeroCalificaciones)
            intent.putExtra("correoAutor", receta.correoAutor)
            startActivity(intent)
        }

        viewPager.adapter = adapter
        dotsIndicator.setViewPager2(viewPager)
    }
}
