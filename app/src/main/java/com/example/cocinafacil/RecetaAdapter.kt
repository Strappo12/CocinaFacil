package com.example.cocinafacil

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.cocinafacil.Receta
import com.google.android.material.bottomsheet.BottomSheetDialog
import java.io.File
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue


open class RecetaAdapter(
    private val context: Context,
    private var lista: List<Receta>,
    private val headerView: View? = null,
    private val modo: String = "ver" // "ver" o "editar"
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_ITEM = 1
    }

    open fun onActualizar(receta: Receta) {
        // Para sobrescribir si se desea
    }

    override fun getItemCount(): Int = lista.size + if (headerView != null) 1 else 0

    override fun getItemViewType(position: Int): Int {
        return if (headerView != null && position == 0) TYPE_HEADER else TYPE_ITEM
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == TYPE_HEADER) {
            HeaderViewHolder(headerView!!)
        } else {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_receta, parent, false)
            RecetaViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is RecetaViewHolder) {
            val realPos = if (headerView != null) position - 1 else position
            val receta = lista[realPos]
            holder.bind(receta)
        }
    }

    inner class HeaderViewHolder(view: View) : RecyclerView.ViewHolder(view)

    inner class RecetaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val imagen: ImageView = itemView.findViewById(R.id.imgReceta)
        private val nombre: TextView = itemView.findViewById(R.id.txtNombre)
        private val categoria: TextView = itemView.findViewById(R.id.txtCategoria)
        private val calificacion: TextView = itemView.findViewById(R.id.txtCalificacion)
        private val btnOpciones: ImageButton = itemView.findViewById(R.id.btnOpciones)



        fun bind(receta: Receta) {
            nombre.text = receta.nombre
            categoria.text = receta.categoria
            val promedioFormateado = String.format("%.1f", receta.calificacion)
            calificacion.text = "$promedioFormateado  (${receta.numeroCalificaciones})"




            val imagenPreview = receta.imagenes.firstOrNull()
            if (!imagenPreview.isNullOrEmpty()) {
                Glide.with(itemView.context)
                    .load(imagenPreview)
                    .placeholder(R.drawable.img_placeholder)
                    .into(imagen)
            } else {
                imagen.setImageResource(R.drawable.img_placeholder)
            }

            itemView.setOnClickListener {
                val intent = Intent(context, DetalleRecetaActivity::class.java).apply {
                    putExtra("nombre", receta.nombre)
                    putExtra("categoria", receta.categoria)
                    putExtra("ingredientes", receta.ingredientes)
                    putExtra("pasos", receta.pasos)
                    putStringArrayListExtra("imagenes", ArrayList(receta.imagenes))
                    putExtra("videoUrl", receta.videoUrl)
                    putExtra("correoAutor", receta.creadorCorreo)
                }
                context.startActivity(intent)
            }

            btnOpciones.setOnClickListener {
                mostrarBottomSheet(receta)
            }


            val firestore = FirebaseFirestore.getInstance()
            val correo = context.getSharedPreferences("datos_usuario", Context.MODE_PRIVATE)
                .getString("correo", "") ?: ""

            val favoritosRef = firestore.collection("favoritos").document("${correo}_${receta.nombre}")

            favoritosRef.get().addOnSuccessListener { documento ->
                receta.esFavorita = documento.exists()
            }

            val iconoDescargado = itemView.findViewById<ImageView>(R.id.iconoDescargado)
            Thread {
                val db = RecetaDatabase.getDatabase(context)
                val recetaLocal = db.recetaDao().obtenerRecetaPorNombre(receta.nombre)

                val yaEstaDescargada = recetaLocal != null
                receta.descargada = yaEstaDescargada

                (itemView.context as? AppCompatActivity)?.runOnUiThread {
                    iconoDescargado.visibility = if (yaEstaDescargada) View.VISIBLE else View.GONE
                    notifyItemChanged(adapterPosition)
                }
            }.start()
            val barraEstado = itemView.findViewById<LinearLayout>(R.id.barraEstado)

            val prefs = context.getSharedPreferences("recetas_descargadas", Context.MODE_PRIVATE)
            val recetasDescargadas = prefs.getStringSet("descargadas", setOf()) ?: setOf()

            val esFavorita = receta.esFavorita
            val estaDescargada = recetasDescargadas.contains(receta.nombre)


            iconoDescargado.visibility = if (estaDescargada) View.VISIBLE else View.GONE

        }

        private fun mostrarBottomSheet(receta: Receta) {
            val layoutInflater = LayoutInflater.from(context)
            val dialog = BottomSheetDialog(context)

            val view = if (modo == "editar") {
                layoutInflater.inflate(R.layout.bottom_sheet_receta_editar, null)
            } else {
                layoutInflater.inflate(R.layout.bottom_sheet_receta, null)
            }



            // Referencias a vistas del BottomSheet
            val iconoFavoritoSheet = view.findViewById<ImageView>(R.id.iconoFavoritoSheet)
            val textoFavoritoSheet = view.findViewById<TextView>(R.id.textoFavoritoSheet)
            val iconoDescargarSheet = view.findViewById<ImageView>(R.id.iconoDescargarSheet)
            val textoDescargarSheet = view.findViewById<TextView>(R.id.textoDescargarSheet)

// Actualizar íconos y textos según el estado actual
            if (modo != "editar") {
                val iconoFavoritoSheet = view.findViewById<ImageView>(R.id.iconoFavoritoSheet)
                val textoFavoritoSheet = view.findViewById<TextView>(R.id.textoFavoritoSheet)
                val iconoDescargarSheet = view.findViewById<ImageView>(R.id.iconoDescargarSheet)
                val textoDescargarSheet = view.findViewById<TextView>(R.id.textoDescargarSheet)

                if (receta.esFavorita) {
                    iconoFavoritoSheet.setImageResource(R.drawable.ic_favorito_tachado)
                    textoFavoritoSheet.text = "Quitar favorito"
                } else {
                    iconoFavoritoSheet.setImageResource(R.drawable.ic_favorito_libro)
                    textoFavoritoSheet.text = "Agregar a favoritos"
                }

                val descargadas = context.getSharedPreferences("recetas_descargadas", Context.MODE_PRIVATE)
                    .getStringSet("descargadas", emptySet()) ?: emptySet()

                if (receta.descargada || descargadas.contains(receta.nombre)) {
                    textoDescargarSheet.text = "Quitar descarga"
                } else {
                    textoDescargarSheet.text = "Descargar receta"
                }
            }


            dialog.setContentView(view)

            val prefs = context.getSharedPreferences("datos_usuario", Context.MODE_PRIVATE)
            val esInvitado = prefs.getBoolean("modoInvitado", false)
            val correoUsuario = prefs.getString("correo", "") ?: ""
            val esAutor = receta.creadorCorreo == correoUsuario

            if (modo == "editar") {
                // Mostrar menú de edición
                view.findViewById<LinearLayout>(R.id.opcionEditar)?.setOnClickListener {
                    val intent = Intent(context, AgregarRecetaActivity::class.java)
                    intent.putExtra("modo", "editar")

                        // Solo agregar el ID si lo tiene
                    if (receta.id != 0) {
                        intent.putExtra("recetaId", receta.id)
                    }

                        // Mandamos los datos directamente
                    intent.putExtra("nombre", receta.nombre)
                    intent.putExtra("categoria", receta.categoria)
                    intent.putExtra("ingredientes", receta.ingredientes)
                    intent.putExtra("pasos", receta.pasos)
                    intent.putStringArrayListExtra("imagenes", ArrayList(receta.imagenes))
                    intent.putExtra("videoUrl", receta.videoUrl)

                    context.startActivity(intent)

                    dialog.dismiss()
                }

                view.findViewById<LinearLayout>(R.id.opcionEliminar)?.setOnClickListener {
                    AlertDialog.Builder(context)
                        .setTitle("¿Eliminar receta?")
                        .setMessage("¿Estás seguro de que deseas eliminar esta receta?")
                        .setPositiveButton("Sí") { _, _ ->
                            eliminarReceta(receta)
                            Toast.makeText(context, "Receta eliminada", Toast.LENGTH_SHORT).show()

                            // Si es descargada también eliminar de Firestore
                            if (receta.descargada) {
                                val correo = FirebaseAuth.getInstance().currentUser?.email
                                if (correo != null) {
                                    val docId = "${correo}_${receta.nombre}"
                                    FirebaseFirestore.getInstance()
                                        .collection("descargas")
                                        .document(docId)
                                        .delete()
                                }
                            }
                        }
                        .setNegativeButton("Cancelar", null)
                        .show()
                    dialog.dismiss()
                }
            } else {
                // Mostrar menú normal para otros usuarios
                view.findViewById<LinearLayout>(R.id.opcionFavorito)?.setOnClickListener {
                    val prefs = context.getSharedPreferences("datos_usuario", Context.MODE_PRIVATE)
                    val correoUsuario = prefs.getString("correo", "") ?: ""

                    if (receta.creadorCorreo == correoUsuario) {
                        Toast.makeText(context, "No puedes guardar tu propia receta como favorita", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                        return@setOnClickListener
                    }

                    val usuario = FirebaseAuth.getInstance().currentUser
                    if (usuario == null) {
                        Toast.makeText(context, "Debes iniciar sesión para guardar recetas", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                        return@setOnClickListener
                    }

                    val correo = usuario.email ?: return@setOnClickListener
                    val docId = "${correo}_${receta.nombre}"
                    val favoritosRef = FirebaseFirestore.getInstance().collection("favoritos").document(docId)

                    val iconoFavoritoSheet = view.findViewById<ImageView>(R.id.iconoFavoritoSheet)
                    val textoFavoritoSheet = view.findViewById<TextView>(R.id.textoFavoritoSheet)

                    favoritosRef.get().addOnSuccessListener { documento ->
                        if (documento.exists()) {
                            // Eliminar de favoritos
                            favoritosRef.delete().addOnSuccessListener {
                                receta.esFavorita = false
                                iconoFavoritoSheet.setImageResource(R.drawable.ic_favorito_libro)
                                textoFavoritoSheet.text = "Agregar a favoritos"
                                Toast.makeText(context, "Eliminado de favoritos", Toast.LENGTH_SHORT).show()
                                notifyDataSetChanged()
                            }
                        } else {
                            // Agregar a favoritos
                            val favorito = hashMapOf(
                                "correo" to correo,
                                "nombre" to receta.nombre,
                                "categoria" to receta.categoria,
                                "imagenes" to receta.imagenes,
                                "ingredientes" to receta.ingredientes,
                                "pasos" to receta.pasos,
                                "videoUrl" to receta.videoUrl,
                                "calificacion" to receta.calificacion,
                                "numeroCalificaciones" to receta.numeroCalificaciones,
                                "correoAutor" to receta.creadorCorreo,
                                "fechaGuardado" to FieldValue.serverTimestamp()
                            )

                            favoritosRef.set(favorito).addOnSuccessListener {
                                receta.esFavorita = true
                                iconoFavoritoSheet.setImageResource(R.drawable.ic_favorito_tachado)
                                textoFavoritoSheet.text = "Quitar favorito"
                                Toast.makeText(context, "Agregado a favoritos", Toast.LENGTH_SHORT).show()
                                notifyDataSetChanged()
                            }
                        }
                    }
                    dialog.dismiss()
                }

                val correo = FirebaseAuth.getInstance().currentUser?.email ?: ""
                val docId = "${correo}_${receta.nombre}"
                val descargaRef = FirebaseFirestore.getInstance().collection("descargas").document(docId)

                view.findViewById<LinearLayout>(R.id.opcionDescargar)?.setOnClickListener {
                    val iconoDescargarSheet = view.findViewById<ImageView>(R.id.iconoDescargarSheet)
                    val textoDescargarSheet = view.findViewById<TextView>(R.id.textoDescargarSheet)

                    descargaRef.get().addOnSuccessListener { documento ->
                        if (documento.exists()) {
                            // Ya estaba descargada → eliminar
                            descargaRef.delete().addOnSuccessListener {
                                receta.descargada = false
                                textoDescargarSheet.text = "Descargar receta"
                                iconoDescargarSheet.setImageResource(R.drawable.ic_descargar)
                                Toast.makeText(context, "Receta eliminada de descargas", Toast.LENGTH_SHORT).show()

                                val db = RecetaDatabase.getDatabase(context)
                                Thread {
                                    db.recetaDao().eliminarRecetaPorNombre(receta.nombre)
                                }.start()

                                notifyDataSetChanged()
                            }
                        } else {
                            // No estaba descargada → guardar
                            val recetaDescargada = hashMapOf(
                                "correo" to correo,
                                "nombre" to receta.nombre,
                                "categoria" to receta.categoria,
                                "imagenes" to receta.imagenes,
                                "ingredientes" to receta.ingredientes,
                                "pasos" to receta.pasos,
                                "videoUrl" to receta.videoUrl,
                                "calificacion" to receta.calificacion,
                                "numeroCalificaciones" to receta.numeroCalificaciones,
                                "correoAutor" to receta.creadorCorreo, // ✅ Agregado
                                "fechaGuardado" to FieldValue.serverTimestamp()
                            )

                            descargaRef.set(recetaDescargada).addOnSuccessListener {
                                receta.descargada = true
                                textoDescargarSheet.text = "Quitar descarga"
                                iconoDescargarSheet.setImageResource(R.drawable.ic_descargar)
                                Toast.makeText(context, "Receta descargada", Toast.LENGTH_SHORT).show()

                                val db = RecetaDatabase.getDatabase(context)
                                val recetaOffline = receta.copy(descargada = true)
                                Thread {
                                    db.recetaDao().insertarReceta(recetaOffline)
                                }.start()

                                notifyDataSetChanged()
                            }
                        }
                    }
                }


                view.findViewById<LinearLayout>(R.id.opcionNoInteresa)?.setOnClickListener {
                    Toast.makeText(context, "Marcado como no interesante", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }
            }

            // Cancelar (en ambos casos)
            view.findViewById<LinearLayout>(R.id.opcionCancelar)?.setOnClickListener {
                dialog.dismiss()
            }

            dialog.show()
        }
    }

    fun actualizarLista(nuevasRecetas: List<Receta>) {
        lista = nuevasRecetas.map { it.copy() }
        notifyDataSetChanged()
    }
    fun eliminarReceta(receta: Receta) {
        if (context is EliminarRecetaListener) {
            context.eliminarRecetaDesdeAdapter(receta)
        }
    }
}
