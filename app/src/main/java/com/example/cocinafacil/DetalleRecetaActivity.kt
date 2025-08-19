package com.example.cocinafacil

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.bottomsheet.BottomSheetDialog
import android.content.Context
import android.content.SharedPreferences
import com.google.firebase.firestore.FirebaseFirestore


class DetalleRecetaActivity : AppCompatActivity() {
    private var recetaEstaDescargada = false


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle_receta)

        // Vistas
        val viewPager = findViewById<ViewPager2>(R.id.mediaViewPager)
        val txtNombre = findViewById<TextView>(R.id.txtDetalleNombre)
        val txtCategoria = findViewById<TextView>(R.id.txtDetalleCategoria)
        val txtIngredientes = findViewById<TextView>(R.id.txtDetalleIngredientes)
        val txtPasos = findViewById<TextView>(R.id.txtDetallePasos)
        val btnVolver = findViewById<ImageButton>(R.id.btnVolver)
        val btnOpciones = findViewById<ImageButton>(R.id.btnOpciones)
        val ratingVisual = findViewById<RatingBar>(R.id.ratingVisual)
        val txtCalificacionNumero = findViewById<TextView>(R.id.txtCalificacionNumero)
        val ratingUsuario = findViewById<RatingBar>(R.id.ratingUsuario)
        val btnEnviarCalificacion = findViewById<TextView>(R.id.btnEnviarCalificacion)
        val layoutCalificar = findViewById<LinearLayout>(R.id.layoutCalificar)
        val btnMisNotas = findViewById<TextView>(R.id.btnMisNotas)
        val notaPersonal = findViewById<EditText>(R.id.notaPersonal)

        // Datos recibidos
        val nombre = intent.getStringExtra("nombre") ?: "Sin nombre"
        val categoria = intent.getStringExtra("categoria") ?: "Sin categoría"
        val ingredientes = intent.getStringExtra("ingredientes") ?: "Sin ingredientes"
        val pasos = intent.getStringExtra("pasos") ?: "Sin pasos"
        val imagenes = intent.getStringArrayListExtra("imagenes") ?: arrayListOf()
        val videoUrl = intent.getStringExtra("videoUrl")
        val calificacion = intent.getFloatExtra("calificacion", 0f)
        val numeroCalificaciones = intent.getIntExtra("numeroCalificaciones", 0)
        val correoAutor = intent.getStringExtra("correoAutor") ?: ""
        val prefs = getSharedPreferences("datos_usuario", MODE_PRIVATE)
        val correoUsuario = prefs.getString("correo", "") ?: ""


        // Mostrar datos
        txtNombre.text = nombre
        txtCategoria.text = categoria

        val ingredientesFormateados = ingredientes.split("\n")
            .filter { it.isNotBlank() }
            .joinToString("\n") { "• $it" }

        val pasosFormateados = pasos.split("\n")
            .filter { it.isNotBlank() }
            .mapIndexed { index, paso -> "${index + 1}. $paso" }
            .joinToString("\n")

        // Asignar a los TextView
        txtIngredientes.text = ingredientesFormateados
        txtPasos.text = pasosFormateados
        val firestore = FirebaseFirestore.getInstance()
        val idReceta = "${nombre}_${correoAutor}"
        val esInvitado = prefs.getBoolean("modoInvitado", false)

        if (!esInvitado && correoUsuario.isNotEmpty()) {
            firestore.collection("notas_personales")
                .document("$idReceta-$correoUsuario")
                .get()
                .addOnSuccessListener { doc ->
                    if (doc.exists()) {
                        val notaGuardada = doc.getString("nota") ?: ""
                        notaPersonal.setText(notaGuardada)
                    }
                }
        }

        // Mostrar calificación visual
        ratingVisual.rating = calificacion
        txtCalificacionNumero.text = "$calificacion ($numeroCalificaciones)"


        // Guardar calificación
        btnEnviarCalificacion.setOnClickListener {
            val nuevaCalificacion = ratingUsuario.rating.toInt()

            val esInvitado = prefs.getBoolean("modoInvitado", false)

            if (esInvitado || correoUsuario.isEmpty()) {
                Toast.makeText(this, "Debes iniciar sesión para calificar", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val idReceta = "${nombre}_${correoAutor}"
            val firestore = FirebaseFirestore.getInstance()
            val calificacionRef = firestore.collection("calificaciones")
                .document(idReceta)
                .collection("usuarios")
                .document(correoUsuario)

            val nuevaData = mapOf(
                "puntuacion" to nuevaCalificacion,
                "timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )

            calificacionRef.set(nuevaData).addOnSuccessListener {
                Toast.makeText(this, "Gracias por tu calificación", Toast.LENGTH_SHORT).show()
                layoutCalificar.visibility = LinearLayout.GONE
                actualizarPromedioCalificacion(idReceta)
            }.addOnFailureListener {
                Toast.makeText(this, "Error al enviar calificación", Toast.LENGTH_SHORT).show()
            }
        }

        // Alternar notas personales
        btnMisNotas.setOnClickListener {
            notaPersonal.visibility = if (notaPersonal.visibility == EditText.VISIBLE) EditText.GONE else EditText.VISIBLE
            // Verifica si el usuario es invitado
            val prefs = getSharedPreferences("datos_usuario", MODE_PRIVATE)
            val esInvitado = prefs.getBoolean("modoInvitado", false)

            if (esInvitado) {
                // Bloquear botón de notas
                btnMisNotas.isEnabled = false
                btnMisNotas.alpha = 0.5f
                notaPersonal.isEnabled = false
                notaPersonal.alpha = 0.5f

                // Bloquear calificación
                ratingUsuario.isEnabled = false
                btnEnviarCalificacion.isEnabled = false
                btnEnviarCalificacion.alpha = 0.5f

                Toast.makeText(this, "Debes iniciar sesión para agregar notas o calificar.", Toast.LENGTH_SHORT).show()
            }
        }

        // Adaptador carrusel
        val mediaList = mutableListOf<String>().apply {
            addAll(imagenes)
            videoUrl?.let { add(it) }
        }
        val adapter = MediaPagerAdapter(this, mediaList)
        viewPager.adapter = adapter

        // Cerrar
        btnVolver.setOnClickListener {
            finish()
        }

        // Mostrar BottomSheet de opciones
        btnOpciones.setOnClickListener {
            val view = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_detalle, null)
            val dialog = BottomSheetDialog(this)
            dialog.setContentView(view)

            val textoDescargar = view.findViewById<TextView>(R.id.textoDescargar)
            val iconoDescargar = view.findViewById<ImageView>(R.id.iconoDescargar)

            verificarDescargaLocal(nombre) { descargada ->
                recetaEstaDescargada = descargada

                if (recetaEstaDescargada) {
                    textoDescargar.text = "Quitar descarga"
                    iconoDescargar.setImageResource(R.drawable.ic_descargar)
                } else {
                    textoDescargar.text = "Descargar receta"
                    iconoDescargar.setImageResource(R.drawable.ic_descargar)
                }
            }



            val prefs = getSharedPreferences("datos_usuario", MODE_PRIVATE)
            val esInvitado = prefs.getBoolean("modoInvitado", false)

            val textoGuardar = view.findViewById<TextView>(R.id.textoGuardar)
            val iconoGuardar = view.findViewById<ImageView>(R.id.iconoGuardar)
            val correoUsuario = prefs.getString("correo", "") ?: ""
            val nombre = intent.getStringExtra("nombre") ?: ""
            val docId = "${correoUsuario}_${nombre}"
            val favoritosRef = FirebaseFirestore.getInstance().collection("favoritos").document(docId)

            favoritosRef.get().addOnSuccessListener { documento ->
                if (documento.exists()) {
                    textoGuardar.text = "Quitar de favoritos"
                    iconoGuardar.setImageResource(R.drawable.ic_favorito_tachado)
                } else {
                    textoGuardar.text = "Guardar receta"
                    iconoGuardar.setImageResource(R.drawable.ic_favorito_libro)
                }
            }


            view.findViewById<LinearLayout>(R.id.opcionGuardar).setOnClickListener {
                if (esInvitado) {
                    Toast.makeText(this, "Debes iniciar sesión para guardar recetas", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                    return@setOnClickListener
                }

                if (correoUsuario == correoAutor) {
                    Toast.makeText(this, "No puedes guardar tu propia receta como favorita", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                    return@setOnClickListener
                }

                val docId = "${correoUsuario}_${nombre}"
                val favoritosRef = FirebaseFirestore.getInstance().collection("favoritos").document(docId)

                favoritosRef.get().addOnSuccessListener { documento ->
                    if (documento.exists()) {
                        favoritosRef.delete().addOnSuccessListener {
                            Toast.makeText(this, "Eliminado de favoritos", Toast.LENGTH_SHORT).show()
                            dialog.dismiss()
                        }
                    } else {
                        val recetaFavorita = hashMapOf(
                            "correo" to correoUsuario,
                            "nombre" to nombre,
                            "categoria" to categoria,
                            "ingredientes" to ingredientes,
                            "pasos" to pasos,
                            "imagenes" to imagenes,
                            "videoUrl" to videoUrl,
                            "calificacion" to calificacion,
                            "numeroCalificaciones" to numeroCalificaciones,
                            "fechaGuardado" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                        )

                        favoritosRef.set(recetaFavorita).addOnSuccessListener {
                            Toast.makeText(this, "Agregado a favoritos", Toast.LENGTH_SHORT).show()
                            dialog.dismiss()
                        }
                    }
                }
            }

            view.findViewById<LinearLayout>(R.id.opcionDescargar).setOnClickListener {
                val textoDescargar = view.findViewById<TextView>(R.id.textoDescargar)
                val iconoDescargar = view.findViewById<ImageView>(R.id.iconoDescargar)

                val prefsDescargas = getSharedPreferences("descargas", MODE_PRIVATE)
                val recetasDescargadas = prefsDescargas.getStringSet("recetas_descargadas", emptySet())?.toMutableSet() ?: mutableSetOf()
                val yaDescargada = recetaEstaDescargada

                val correoUsuario = prefs.getString("correo", "") ?: ""
                val docId = "${correoUsuario}_${nombre}"
                val descargaRef = FirebaseFirestore.getInstance().collection("descargas").document(docId)

                if (yaDescargada) {
                    // 🧹 Eliminar de Firestore
                    recetaEstaDescargada = false
                    descargaRef.delete()

                    // 🧹 Eliminar de SharedPreferences
                    recetasDescargadas.remove(nombre)
                    prefsDescargas.edit().putStringSet("recetas_descargadas", recetasDescargadas).apply()

                    // 🧹 Eliminar de base de datos local (Room)
                    val db = RecetaDatabase.getDatabase(this)
                    Thread {
                        db.recetaDao().eliminarRecetaPorNombre(nombre)
                    }.start()

                    Toast.makeText(this, "Descarga eliminada", Toast.LENGTH_SHORT).show()

                    textoDescargar.text = "Descargar receta"
                    iconoDescargar.setImageResource(R.drawable.ic_descargar)
                } else {
                    // Descargar como antes
                    val recetaDescargada = hashMapOf(
                        "correo" to correoUsuario,
                        "nombre" to nombre,
                        "categoria" to categoria,
                        "imagenes" to imagenes,
                        "ingredientes" to ingredientes,
                        "pasos" to pasos,
                        "videoUrl" to videoUrl,
                        "fechaGuardado" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                    )

                    descargaRef.set(recetaDescargada).addOnSuccessListener {
                        recetasDescargadas.add(nombre)
                        prefsDescargas.edit().putStringSet("recetas_descargadas", recetasDescargadas).apply()

                        val recetaOffline = Receta(
                            nombre = nombre,
                            categoria = categoria,
                            ingredientes = ingredientes,
                            pasos = pasos,
                            imagenes = imagenes,
                            videoUrl = videoUrl ?: "",
                            creadorCorreo = correoAutor,
                            descargada = true
                        )

                        val db = RecetaDatabase.getDatabase(this)
                        Thread {
                            db.recetaDao().insertarReceta(recetaOffline)
                        }.start()

                        Toast.makeText(this, "Receta descargada", Toast.LENGTH_SHORT).show()

                        textoDescargar.text = "Quitar descarga"
                        iconoDescargar.setImageResource(R.drawable.ic_descargar)
                    }
                    recetaEstaDescargada = true
                }

                dialog.dismiss()
            }



            view.findViewById<LinearLayout>(R.id.opcionCompartir).setOnClickListener {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "Receta: $nombre")
                }
                startActivity(Intent.createChooser(shareIntent, "Compartir con"))
                dialog.dismiss()
            }

            view.findViewById<LinearLayout>(R.id.opcionCancelar).setOnClickListener {
                dialog.dismiss()
            }

            dialog.show()
        }

        Thread {
            val db = RecetaDatabase.getDatabase(this)
            val recetaLocal = db.recetaDao().obtenerRecetaPorNombre(nombre)
            recetaEstaDescargada = recetaLocal != null
        }


    }

    override fun onResume() {
        super.onResume()

        val prefs = getSharedPreferences("datos_usuario", MODE_PRIVATE)
        val esInvitado = prefs.getBoolean("modoInvitado", false)
        val correoUsuario = prefs.getString("correo", "") ?: ""

        val nombre = intent.getStringExtra("nombre") ?: return
        val correoAutor = intent.getStringExtra("correoAutor") ?: return

        if (!esInvitado && correoUsuario.isNotEmpty()) {
            verificarSiYaCalifico(nombre, correoAutor, correoUsuario)
        }
    }

    private fun verificarSiYaCalifico(nombre: String, correoAutor: String, correoUsuario: String) {
        if (correoUsuario.isBlank()) return

        // No permitir calificar si es el autor
        if (correoUsuario == correoAutor) {
            val layoutCalificar = findViewById<LinearLayout>(R.id.layoutCalificar)
            layoutCalificar.visibility = LinearLayout.GONE
            return
        }

        val idReceta = "${nombre}_${correoAutor}"

        val docRef = FirebaseFirestore.getInstance()
            .collection("calificaciones")
            .document(idReceta)
            .collection("usuarios")
            .document(correoUsuario)

        docRef.get().addOnSuccessListener { documento ->
            val layoutCalificar = findViewById<LinearLayout>(R.id.layoutCalificar)
            val ratingUsuario = findViewById<RatingBar>(R.id.ratingUsuario)

            if (documento.exists()) {
                val puntuacion = documento.getLong("puntuacion")?.toFloat() ?: 0f

                // Mostrar puntuación que dio el usuario
                ratingUsuario.rating = puntuacion
                layoutCalificar.visibility = LinearLayout.GONE
            } else {
                layoutCalificar.visibility = LinearLayout.VISIBLE
            }

            // También actualizar el promedio visible
            actualizarPromedioCalificacion(idReceta)
        }
    }



    private fun actualizarPromedioCalificacion(idReceta: String) {
        val firestore = FirebaseFirestore.getInstance()

        firestore.collection("calificaciones")
            .document(idReceta)
            .collection("usuarios")
            .get()
            .addOnSuccessListener { snapshot ->
                val lista = snapshot.mapNotNull { it.getLong("puntuacion")?.toFloat() }
                if (lista.isNotEmpty()) {
                    val promedio = lista.average().toFloat()
                    val cantidad = lista.size

                    // Actualizar visualmente
                    val ratingVisual = findViewById<RatingBar>(R.id.ratingVisual)
                    val txtCalificacionNumero = findViewById<TextView>(R.id.txtCalificacionNumero)
                    ratingVisual.rating = promedio
                    txtCalificacionNumero.text = "$promedio ($cantidad)"

                    // Actualizar Firestore en la receta original
                    val nombre = intent.getStringExtra("nombre") ?: return@addOnSuccessListener
                    val correoAutor = intent.getStringExtra("correoAutor") ?: return@addOnSuccessListener

                    firestore.collection("recetas")
                        .whereEqualTo("nombre", nombre)
                        .whereEqualTo("correoAutor", correoAutor)
                        .get()
                        .addOnSuccessListener { resultado ->
                            for (doc in resultado) {
                                firestore.collection("recetas").document(doc.id)
                                    .update(
                                        mapOf(
                                            "calificacion" to promedio,
                                            "numeroCalificaciones" to cantidad
                                        )
                                    )
                            }
                        }
                }
            }
    }

    private fun verificarDescargaLocal(nombre: String, onResult: (Boolean) -> Unit) {
        Thread {
            val db = RecetaDatabase.getDatabase(this)
            val recetaLocal = db.recetaDao().obtenerRecetaPorNombre(nombre)
            val descargada = recetaLocal != null

            runOnUiThread {
                onResult(descargada)
            }
        }.start()
    }

    override fun onPause() {
        super.onPause()

        val prefs = getSharedPreferences("datos_usuario", MODE_PRIVATE)
        val esInvitado = prefs.getBoolean("modoInvitado", false)
        val correoUsuario = prefs.getString("correo", "") ?: ""

        if (!esInvitado && correoUsuario.isNotEmpty()) {
            val nombre = intent.getStringExtra("nombre") ?: return
            val correoAutor = intent.getStringExtra("correoAutor") ?: return
            val idReceta = "${nombre}_${correoAutor}"

            val nota = findViewById<EditText>(R.id.notaPersonal).text.toString()

            if (nota.isNotBlank()) {
                val firestore = FirebaseFirestore.getInstance()
                val docRef = firestore.collection("notas_personales")
                    .document("$idReceta-$correoUsuario")

                docRef.set(
                    mapOf(
                        "nota" to nota,
                        "timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                    )
                )
            }
        }



    }



    private fun marcarComoDescargada(context: Context, nombreReceta: String) {
        val prefs = context.getSharedPreferences("descargas", MODE_PRIVATE)
        val recetas = prefs.getStringSet("recetas_descargadas", mutableSetOf())!!.toMutableSet()
        recetas.add(nombreReceta)
        prefs.edit().putStringSet("recetas_descargadas", recetas).apply()
    }
}
