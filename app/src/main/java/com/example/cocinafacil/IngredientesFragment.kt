package com.example.cocinafacil

import android.app.Activity
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.appcompat.widget.PopupMenu
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import android.view.inputmethod.InputMethodManager



class IngredientesFragment : Fragment() {




    private lateinit var textoVacio: TextView
    private lateinit var contenedorIngredientes: LinearLayout
    private lateinit var btnAgregarIngrediente: ImageButton
    private lateinit var burbujaIngrediente: RelativeLayout
    private lateinit var edtNuevoIngrediente: EditText
    private lateinit var btnGuardarIngrediente: ImageButton
    private lateinit var btnCerrarBurbujaIngrediente: ImageButton
    private var ingredienteEditando: String? = null
    private var layoutEditando: LinearLayout? = null

    private var indiceEditando: Int = -1



    private val ingredientes = mutableListOf<String>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_ingredientes, container, false)


        textoVacio = view.findViewById(R.id.textoVacioIngredientes)
        contenedorIngredientes = view.findViewById(R.id.contenedorIngredientes)
        btnAgregarIngrediente = view.findViewById(R.id.btnAgregarIngrediente)
        burbujaIngrediente = view.findViewById(R.id.burbujaIngrediente)
        edtNuevoIngrediente = view.findViewById(R.id.edtNuevoIngrediente)
        btnGuardarIngrediente = view.findViewById(R.id.btnGuardarIngrediente)
        btnCerrarBurbujaIngrediente = view.findViewById(R.id.btnCerrarBurbujaIngrediente)




        btnAgregarIngrediente.setOnClickListener {
            burbujaIngrediente.visibility = View.VISIBLE
            edtNuevoIngrediente.text.clear()
        }

        btnCerrarBurbujaIngrediente.setOnClickListener {
            burbujaIngrediente.visibility = View.GONE
            edtNuevoIngrediente.text.clear()

            ingredienteEditando?.let {
                ingredientes.add(indiceEditando, it)
                layoutEditando?.let { layout ->
                    contenedorIngredientes.addView(layout, indiceEditando)
                }
                ingredienteEditando = null
                layoutEditando = null
                indiceEditando = -1
            }

            textoVacio.visibility = if (ingredientes.isEmpty()) View.VISIBLE else View.GONE
        }



        btnGuardarIngrediente.setOnClickListener {
            val ingrediente = edtNuevoIngrediente.text.toString().trim()
            if (ingrediente.isNotEmpty()) {
                if (ingredienteEditando != null && layoutEditando != null && indiceEditando != -1) {
                    ingredientes.add(indiceEditando, ingrediente)
                    agregarTarjetaIngrediente(ingrediente, indiceEditando)
                    ingredienteEditando = null
                    layoutEditando = null
                    indiceEditando = -1
                } else {
                    ingredientes.add(ingrediente)
                    agregarTarjetaIngrediente(ingrediente)
                }
                burbujaIngrediente.visibility = View.GONE
                edtNuevoIngrediente.text.clear()
                textoVacio.visibility = if (ingredientes.isEmpty()) View.VISIBLE else View.GONE

                val imm = requireContext().getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(edtNuevoIngrediente.windowToken, 0)
            } else {
                Toast.makeText(requireContext(), "Escribe un ingrediente", Toast.LENGTH_SHORT).show()
            }
        }


        ingredientes.addAll(IngredientesPasosRepository.ingredientes)
        ingredientes.forEach { agregarTarjetaIngrediente(it) }

        if (ingredientes.isNotEmpty()) {
            textoVacio.visibility = View.GONE
        }
        observarTeclado(btnAgregarIngrediente)

        return view
    }

    private fun observarTeclado(fab: ImageButton) {
        val rootView = requireActivity().window.decorView.findViewById<View>(android.R.id.content)
        rootView.viewTreeObserver.addOnGlobalLayoutListener {
            val r = android.graphics.Rect()
            rootView.getWindowVisibleDisplayFrame(r)
            val screenHeight = rootView.rootView.height
            val keypadHeight = screenHeight - r.bottom

            fab.visibility = if (keypadHeight > screenHeight * 0.15) View.GONE else View.VISIBLE
        }
    }

    private fun agregarTarjetaIngrediente(ingrediente: String, posicion: Int = -1) {
        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 8, 0, 8)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 8, 0, 8)
            }
        }

        // Punto (afuera)
        val punto = TextView(requireContext()).apply {
            text = "•"
            setTextColor(ContextCompat.getColor(requireContext(), R.color.black))
            textSize = 18f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            ).apply {
                gravity = Gravity.CENTER_VERTICAL
                setMargins(0, 0, 12, 0)
            }
            gravity = Gravity.CENTER
        }

        // Contenedor de fondo gris
        val contenedorInterno = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundResource(R.drawable.edittext_borde_gris)
            setPadding(16, 16, 16, 16)
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
            gravity = Gravity.CENTER_VERTICAL
        }

        // Texto del ingrediente (editable al tocar)
        val txtIngrediente = TextView(requireContext()).apply {
            text = ingrediente
            setTextColor(ContextCompat.getColor(requireContext(), R.color.black))
            textSize = 16f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            gravity = Gravity.CENTER_VERTICAL
        }

        // Listener para editar el ingrediente
        txtIngrediente.setOnClickListener {
            edtNuevoIngrediente.setText(ingrediente)
            burbujaIngrediente.visibility = View.VISIBLE
            ingredienteEditando = ingrediente
            layoutEditando = layout
            indiceEditando = contenedorIngredientes.indexOfChild(layout)
            contenedorIngredientes.removeView(layout)
            ingredientes.remove(ingrediente)
        }


        // Botón de 3 puntos
        val btnOpciones = ImageButton(requireContext()).apply {
            setImageResource(R.drawable.ic_more_vert)
            background = null
            setColorFilter(ContextCompat.getColor(requireContext(), android.R.color.darker_gray))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        btnOpciones.setOnClickListener {
            mostrarMenuOpciones(btnOpciones, ingrediente, layout)
        }

        contenedorInterno.addView(txtIngrediente)
        contenedorInterno.addView(btnOpciones)

        layout.addView(punto)
        layout.addView(contenedorInterno)

        if (posicion >= 0 && posicion <= contenedorIngredientes.childCount) {
            contenedorIngredientes.addView(layout, posicion)
        } else {
            contenedorIngredientes.addView(layout)
        }

    }


    private fun mostrarMenuOpciones(view: View, ingrediente: String, layout: LinearLayout) {
        val popup = PopupMenu(requireContext(), view, Gravity.END, 0, R.style.CustomPopupMenu)
        popup.menuInflater.inflate(R.menu.menu_opciones_ingrediente, popup.menu)

        val eliminar = popup.menu.findItem(R.id.eliminar)
        eliminar.title = "Eliminar ingrediente"
        eliminar.icon = ContextCompat.getDrawable(requireContext(), R.drawable.ic_basura_rojo)

        popup.setOnMenuItemClickListener {
            if (it.itemId == R.id.eliminar) {
                ingredientes.remove(ingrediente)
                contenedorIngredientes.removeView(layout)
                if (ingredientes.isEmpty()) textoVacio.visibility = View.VISIBLE
                true
            } else false
        }

        // Forzar que se muestren los íconos
        try {
            val field = popup.javaClass.getDeclaredField("mPopup")
            field.isAccessible = true
            val menuPopupHelper = field.get(popup)
            val method = menuPopupHelper.javaClass.getDeclaredMethod("setForceShowIcon", Boolean::class.java)
            method.invoke(menuPopupHelper, true)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        popup.show()
    }

    fun obtenerIngredientes(): List<String> {
        return ingredientes
    }
}

