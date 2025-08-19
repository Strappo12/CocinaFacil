package com.example.cocinafacil

import android.app.Activity
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.appcompat.widget.PopupMenu
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import android.view.inputmethod.InputMethodManager


class PasosFragment : Fragment() {



    private lateinit var textoVacioPasos: TextView
    private lateinit var contenedorPasos: LinearLayout
    private lateinit var btnAgregarPaso: ImageButton
    private lateinit var burbujaPaso: RelativeLayout
    private lateinit var edtNuevoPaso: EditText
    private lateinit var btnGuardarPaso: ImageButton
    private lateinit var btnCerrarBurbujaPaso: ImageButton
    private lateinit var txtNumeroPaso: TextView
    private var pasoEditando: String? = null
    private var layoutEditando: LinearLayout? = null

    private var indiceEditando: Int = -1

    private val pasos = mutableListOf<String>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_pasos, container, false)


        textoVacioPasos = view.findViewById(R.id.textoVacioPasos)
        contenedorPasos = view.findViewById(R.id.contenedorPasos)
        btnAgregarPaso = view.findViewById(R.id.btnAgregarPaso)
        burbujaPaso = view.findViewById(R.id.burbujaPaso)
        txtNumeroPaso = view.findViewById(R.id.txtNumeroPaso)
        btnCerrarBurbujaPaso = view.findViewById(R.id.btnCerrarBurbujaPaso)
        btnGuardarPaso = view.findViewById(R.id.btnGuardarPaso)
        edtNuevoPaso = view.findViewById(R.id.edtNuevoPaso)




        btnAgregarPaso.setOnClickListener {
            pasoEditando = null
            layoutEditando = null
            indiceEditando = -1
            edtNuevoPaso.text.clear()
            mostrarBurbujaPaso()
        }


        btnCerrarBurbujaPaso.setOnClickListener {
            burbujaPaso.visibility = View.GONE
            edtNuevoPaso.text.clear()

            pasoEditando?.let {
                pasos.add(indiceEditando, it)
                layoutEditando?.let { layout ->
                    contenedorPasos.addView(layout, indiceEditando)
                }
                pasoEditando = null
                layoutEditando = null
                indiceEditando = -1
            }

            textoVacioPasos.visibility = if (pasos.isEmpty()) View.VISIBLE else View.GONE
        }

        btnGuardarPaso.setOnClickListener {
            val pasoRaw = edtNuevoPaso.text.toString().trim()
            if (pasoRaw.isNotEmpty()) {
                val pasoFormateado = pasoRaw.replace("\n", " ").replace(Regex("\\s+"), " ").trim()

                if (pasoEditando != null && layoutEditando != null && indiceEditando != -1) {
                    pasos.add(indiceEditando, pasoFormateado)
                    agregarTarjetaPaso(pasoFormateado, indiceEditando)
                    pasoEditando = null
                    layoutEditando = null
                    indiceEditando = -1
                } else {
                    pasos.add(pasoFormateado)
                    agregarTarjetaPaso(pasoFormateado)
                }

                mostrarBurbujaPaso()
                burbujaPaso.visibility = View.GONE
                edtNuevoPaso.text.clear()
                textoVacioPasos.visibility = if (pasos.isEmpty()) View.VISIBLE else View.GONE

                val imm = requireContext().getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(edtNuevoPaso.windowToken, 0)
            } else {
                Toast.makeText(requireContext(), "Escribe un paso", Toast.LENGTH_SHORT).show()
            }
        }

        pasos.addAll(IngredientesPasosRepository.pasos)
        pasos.forEach { agregarTarjetaPaso(it) }

        if (pasos.isNotEmpty()) {
            textoVacioPasos.visibility = View.GONE
        }
        observarTeclado(btnAgregarPaso)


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

    fun obtenerPasos(): List<String> {
        return pasos
    }

    private fun mostrarBurbujaPaso() {
        burbujaPaso.visibility = View.VISIBLE

        txtNumeroPaso.text = if (indiceEditando != -1) {
            "Paso ${indiceEditando + 1}"
        } else {
            "Paso ${pasos.size + 1}"
        }
    }

    private fun agregarTarjetaPaso(paso: String, posicion: Int = -1) {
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

        // Número afuera (reemplaza al punto)
        val numero = if (posicion >= 0) posicion + 1 else contenedorPasos.childCount + 1
        val numeroPaso = TextView(requireContext()).apply {
            text = "$numero."
            setTextColor(ContextCompat.getColor(requireContext(), R.color.black))
            textSize = 16f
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

        // Texto del paso (editable al tocar)
        val txtPaso = TextView(requireContext()).apply {
            text = paso
            setTextColor(ContextCompat.getColor(requireContext(), R.color.black))
            textSize = 16f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            gravity = Gravity.CENTER_VERTICAL
        }

        txtPaso.setOnClickListener {
            edtNuevoPaso.setText(paso)
            pasoEditando = paso
            layoutEditando = layout
            indiceEditando = contenedorPasos.indexOfChild(layout)
            contenedorPasos.removeView(layout)
            pasos.remove(paso)
            mostrarBurbujaPaso() // ✅ debe ir al final
        }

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
            mostrarMenuOpciones(btnOpciones, paso, layout)
        }

        contenedorInterno.addView(txtPaso)
        contenedorInterno.addView(btnOpciones)

        layout.addView(numeroPaso)
        layout.addView(contenedorInterno)

        if (posicion >= 0 && posicion <= contenedorPasos.childCount) {
            contenedorPasos.addView(layout, posicion)
        } else {
            contenedorPasos.addView(layout)
        }
    }

    private fun mostrarMenuOpciones(view: View, paso: String, layout: LinearLayout) {
        val popup = PopupMenu(requireContext(), view, Gravity.END, 0, R.style.CustomPopupMenu)
        popup.menuInflater.inflate(R.menu.menu_opciones_paso, popup.menu)

        val eliminar = popup.menu.findItem(R.id.eliminar)
        eliminar.title = "Eliminar paso"
        eliminar.icon = ContextCompat.getDrawable(requireContext(), R.drawable.ic_basura_rojo)

        popup.setOnMenuItemClickListener {
            if (it.itemId == R.id.eliminar) {
                pasos.remove(paso)
                contenedorPasos.removeView(layout)
                if (pasos.isEmpty()) textoVacioPasos.visibility = View.VISIBLE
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
}