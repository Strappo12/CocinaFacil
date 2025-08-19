package com.example.cocinafacil

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.*
import android.view.animation.AnimationUtils
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class NavegarFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: RecetaAdapter
    private lateinit var buscadorEditText: EditText

    private lateinit var btnComida: TextView
    private lateinit var btnCena: TextView
    private lateinit var btnDesayuno: TextView
    private lateinit var btnPostre: TextView
    private var categoriaSeleccionada: String? = null

    private var todasLasRecetas = listOf<Receta>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val rootView = inflater.inflate(R.layout.fragment_navegar, container, false)

        recyclerView = rootView.findViewById(R.id.recetasRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.visibility = View.GONE

        val headerView = inflater.inflate(R.layout.item_encabezado_navegar, container, false)
        buscadorEditText = headerView.findViewById(R.id.buscadorEditText)
        btnComida = headerView.findViewById(R.id.btnComida)
        btnCena = headerView.findViewById(R.id.btnCena)
        btnDesayuno = headerView.findViewById(R.id.btnDesayuno)
        btnPostre = headerView.findViewById(R.id.btnPostre)

        adapter = RecetaAdapter(requireContext(), emptyList(), headerView)
        recyclerView.adapter = adapter

        cargarRecetasDesdeFirestore()

        buscadorEditText.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = filtrarRecetas()
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        btnComida.setOnClickListener { toggleCategoria("Comida", btnComida) }
        btnCena.setOnClickListener { toggleCategoria("Cena", btnCena) }
        btnDesayuno.setOnClickListener { toggleCategoria("Desayuno", btnDesayuno) }
        btnPostre.setOnClickListener { toggleCategoria("Postre", btnPostre) }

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
                val recetas = result.mapNotNull { doc ->
                    try {
                        doc.toObject(RecetaRemota::class.java).toReceta()
                    } catch (e: Exception) {
                        e.printStackTrace()
                        null
                    }
                }
                todasLasRecetas = recetas
                filtrarRecetas()
                recyclerView.visibility = View.VISIBLE
            }
            .addOnFailureListener {
                Toast.makeText(context, "Error al cargar recetas", Toast.LENGTH_SHORT).show()
            }
    }

    private fun toggleCategoria(categoria: String, boton: TextView) {
        val estabaSeleccionada = categoriaSeleccionada == categoria
        val scaleAnim = AnimationUtils.loadAnimation(requireContext(), R.anim.scale_up)

        listOf(btnComida, btnCena, btnDesayuno, btnPostre).forEach {
            it.setBackgroundResource(R.drawable.categoria_background)
            it.clearAnimation()
        }

        if (estabaSeleccionada) {
            categoriaSeleccionada = null
        } else {
            categoriaSeleccionada = categoria
            boton.setBackgroundResource(R.drawable.categoria_background_activa)
            boton.startAnimation(scaleAnim)
        }

        filtrarRecetas()
    }

    private fun filtrarRecetas() {
        val textoBuscado = buscadorEditText.text.toString().trim().lowercase()
        val recetasFiltradas = todasLasRecetas.filter { receta ->
            val coincideCategoria = categoriaSeleccionada?.let { cat ->
                receta.categoria.equals(cat, ignoreCase = true)
            } ?: true
            val coincideTexto = receta.nombre.lowercase().contains(textoBuscado) ||
                    receta.ingredientes.lowercase().contains(textoBuscado) ||
                    receta.pasos.lowercase().contains(textoBuscado)
            coincideCategoria && coincideTexto
        }
        adapter.actualizarLista(recetasFiltradas)
    }
}
