
package com.example.cocinafacil

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.tbuonomo.viewpagerdotsindicator.DotsIndicator
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs
import androidx.appcompat.app.AlertDialog
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Call
import okhttp3.Callback
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException
import android.os.Handler
import android.os.Looper
import android.util.Log


class AgregarRecetaActivity : AppCompatActivity() {

    private lateinit var carruselImagenes: ViewPager2
    private lateinit var fondoDecorativo: ImageView
    private lateinit var videoVistaPrevia: VideoView
    private lateinit var indicadorView: DotsIndicator

    private lateinit var txtAgregarMedia: TextView
    private lateinit var spinnerCategoria: Spinner
    private lateinit var edtNombre: EditText
    private lateinit var btnEditarIngredientes: TextView
    private lateinit var btnEditarPasos: TextView
    private lateinit var txtIngredientesVista: TextView
    private lateinit var txtPasosVista: TextView
    private lateinit var seccionInicialIngredientes: LinearLayout
    private lateinit var seccionListaIngredientes: LinearLayout
    private lateinit var seccionInicialPasos: LinearLayout
    private lateinit var seccionListaPasos: LinearLayout

    private val imagenesSeleccionadas = mutableListOf<String>()
    private var videoSeleccionado: String? = null
    private var modo: String = "agregar"
    private var recetaId: Int? = null


    private val REQUEST_GALERIA = 1001
    private val REQUEST_CAMARA = 1002
    private val REQUEST_VIDEO = 1003

    private lateinit var progressBar: ProgressBar


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agregar_receta)

        // Inicializar vistas después del setContentView
        carruselImagenes = findViewById(R.id.carrusel_Imagenes)
        fondoDecorativo = findViewById(R.id.fondoDecorativo)
        videoVistaPrevia = findViewById(R.id.videoVistaPrevia)
        indicadorView = findViewById(R.id.indicadorImagenes)
        progressBar = findViewById(R.id.progresoGuardando)


        txtAgregarMedia = findViewById(R.id.txtAgregarMedia)
        spinnerCategoria = findViewById(R.id.spinnerCategoria)
        edtNombre = findViewById(R.id.edtNombre)
        btnEditarIngredientes = findViewById(R.id.btnEditarIngredientes)
        btnEditarPasos = findViewById(R.id.btnEditarPasos)
        txtIngredientesVista = findViewById(R.id.txtIngredientesVista)
        txtPasosVista = findViewById(R.id.txtPasosVista)
        seccionInicialIngredientes = findViewById(R.id.seccionInicialIngredientes)
        seccionListaIngredientes = findViewById(R.id.seccionListaIngredientes)
        seccionInicialPasos = findViewById(R.id.seccionInicialPasos)
        seccionListaPasos = findViewById(R.id.seccionListaPasos)

        findViewById<ImageButton>(R.id.btnVolver).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("¿Salir sin guardar?")
                .setMessage("Perderás los cambios no guardados.")
                .setPositiveButton("Salir") { _, _ -> finish() }
                .setNegativeButton("Cancelar", null)
                .show()
        }
        findViewById<TextView>(R.id.btnHecho).setOnClickListener { guardarReceta() }
        txtAgregarMedia.setOnClickListener { mostrarBottomSheetOpciones() }

        btnEditarIngredientes.setOnClickListener {
            val intent = Intent(this, IngredientesPasosTabsActivity::class.java)
            intent.putExtra("tipo", "ingredientes")
            startActivityForResult(intent, 999)
        }

        btnEditarPasos.setOnClickListener {
            val intent = Intent(this, IngredientesPasosTabsActivity::class.java)
            intent.putExtra("tipo", "pasos")
            startActivityForResult(intent, 999)
        }

        val categorias = listOf("Comida", "Cena", "Desayuno", "Postre")
        val adaptadorSpinner = ArrayAdapter(this, android.R.layout.simple_spinner_item, categorias)
        adaptadorSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategoria.adapter = adaptadorSpinner

        mostrarIngredientesYPasos()

        modo = intent.getStringExtra("modo") ?: "agregar"
        recetaId = intent.getIntExtra("recetaId", -1).takeIf { it != -1 }

        if (modo == "agregar") {
            IngredientesPasosRepository.limpiar()
        } else if (modo == "editar" && recetaId != null) {
            cargarDatosReceta(recetaId!!)
        }
        else if (modo == "editar") {
            // Recuperar los datos directamente del intent
            edtNombre.setText(intent.getStringExtra("nombre") ?: "")
            val categoriaReceta = intent.getStringExtra("categoria") ?: ""

            // Seleccionar categoría
            val index = (0 until spinnerCategoria.count).firstOrNull {
                spinnerCategoria.getItemAtPosition(it).toString().equals(categoriaReceta, ignoreCase = true)
            } ?: 0
            spinnerCategoria.setSelection(index)

            // Imágenes
            imagenesSeleccionadas.clear()
            imagenesSeleccionadas.addAll(intent.getStringArrayListExtra("imagenes") ?: emptyList())
            if (imagenesSeleccionadas.isNotEmpty()) {
                carruselImagenes.adapter = CarruselImagenAdapter(imagenesSeleccionadas)
                carruselImagenes.visibility = View.VISIBLE
                fondoDecorativo.visibility = View.GONE
                indicadorView.setViewPager2(carruselImagenes)
                indicadorView.visibility = View.VISIBLE
            }

            // Video
            videoSeleccionado = intent.getStringExtra("videoUrl")
            if (!videoSeleccionado.isNullOrEmpty()) {
                videoVistaPrevia.setVideoURI(Uri.parse(videoSeleccionado))
                videoVistaPrevia.visibility = View.VISIBLE
                videoVistaPrevia.start()
            }

            // Ingredientes y pasos
            IngredientesPasosRepository.ingredientes =
                (intent.getStringExtra("ingredientes") ?: "").split("\n").toMutableList()

            IngredientesPasosRepository.pasos =
                (intent.getStringExtra("pasos") ?: "").split("\n").toMutableList()

            mostrarIngredientesYPasos()
        }

    }

    private fun cargarDatosReceta(id: Int) {
        val db = RecetaDatabase.getDatabase(this)
        lifecycleScope.launch {
            val receta = db.recetaDao().obtenerRecetaPorId(id)
            receta?.let {
                // Nombre
                edtNombre.setText(it.nombre)

                // Categoría
                val count = spinnerCategoria.count
                var index = 0
                for (i in 0 until count) {
                    val item = spinnerCategoria.getItemAtPosition(i).toString()
                    if (item.equals(it.categoria, ignoreCase = true)) {
                        index = i
                        break
                    }
                }
                spinnerCategoria.setSelection(index)

                // Imágenes
                imagenesSeleccionadas.clear()
                imagenesSeleccionadas.addAll(it.imagenes)

                if (imagenesSeleccionadas.isNotEmpty()) {
                    carruselImagenes.adapter = CarruselImagenAdapter(imagenesSeleccionadas)
                    carruselImagenes.setPageTransformer { page, position ->
                        val scale = 0.85f + (1 - abs(position)) * 0.15f
                        page.scaleX = scale
                        page.scaleY = scale
                        page.alpha = 0.5f + (1 - abs(position)) * 0.5f
                    }
                    carruselImagenes.visibility = View.VISIBLE
                    indicadorView.setViewPager2(carruselImagenes)
                    indicadorView.visibility = View.VISIBLE
                    fondoDecorativo.visibility = View.GONE
                }

                // Video
                if (!it.videoUrl.isNullOrEmpty()) {
                    videoSeleccionado = it.videoUrl
                    videoVistaPrevia.setVideoURI(Uri.parse(it.videoUrl))
                    videoVistaPrevia.visibility = View.VISIBLE
                    videoVistaPrevia.start()
                }

                // Ingredientes y pasos
                IngredientesPasosRepository.ingredientes = it.ingredientes.split("\n").toMutableList()
                IngredientesPasosRepository.pasos = it.pasos.split("\n").toMutableList()

                mostrarIngredientesYPasos()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        mostrarIngredientesYPasos()
    }

    private fun mostrarIngredientesYPasos() {
        val ingredientes = IngredientesPasosRepository.ingredientes
        val pasos = IngredientesPasosRepository.pasos

        if (ingredientes.isNotEmpty()) {
            seccionInicialIngredientes.visibility = View.GONE
            seccionListaIngredientes.visibility = View.VISIBLE
            txtIngredientesVista.text = ingredientes.joinToString("\n") { "• $it" }
        } else {
            seccionInicialIngredientes.visibility = View.VISIBLE
            seccionListaIngredientes.visibility = View.GONE
            txtIngredientesVista.text = "(Aquí se mostrarán los ingredientes)"
        }

        if (pasos.isNotEmpty()) {
            seccionInicialPasos.visibility = View.GONE
            seccionListaPasos.visibility = View.VISIBLE
            txtPasosVista.text = pasos.mapIndexed { i, paso -> "${i + 1}. $paso" }.joinToString("\n")
        } else {
            seccionInicialPasos.visibility = View.VISIBLE
            seccionListaPasos.visibility = View.GONE
            txtPasosVista.text = "(Aquí se mostrarán los pasos)"
        }
    }

    private fun guardarReceta() {
        val nombre = edtNombre.text.toString().trim()
        val categoria = spinnerCategoria.selectedItem?.toString()?.trim() ?: ""
        val prefs = getSharedPreferences("datos_usuario", MODE_PRIVATE)
        val correoUsuario = prefs.getString("correo", "") ?: ""

        val ingredientesList = IngredientesPasosRepository.ingredientes.toList()
        val pasosList = IngredientesPasosRepository.pasos.toList()

        if (imagenesSeleccionadas.isEmpty()) {
            Toast.makeText(this, "Debes seleccionar al menos una imagen", Toast.LENGTH_SHORT).show()
            return
        }

        if (nombre.isEmpty() || ingredientesList.isEmpty() || pasosList.isEmpty() || categoria.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        progressBar.visibility = View.VISIBLE
        Toast.makeText(this, "Subiendo imágenes...", Toast.LENGTH_SHORT).show()
        Log.d("Cloudinary", "📤 Iniciando subida de imágenes...")

        val imagenesSubidas = mutableListOf<String>()
        val imagenesLocales = imagenesSeleccionadas.map { File(it) }
        var subidas = 0

        fun finalizar() {
            val recetaMap = hashMapOf(
                "nombre" to nombre,
                "categoria" to categoria,
                "correoAutor" to correoUsuario,
                "imagenes" to imagenesSubidas,
                "videoUrl" to videoSeleccionado,
                "ingredientes" to ingredientesList,
                "pasos" to pasosList,
                "calificacion" to 0.0,
                "numeroCalificaciones" to 0,
                "fechaCreacion" to FieldValue.serverTimestamp()
            )

            val firestore = FirebaseFirestore.getInstance()
            val coleccion = firestore.collection("recetas")

            if (modo == "editar" && recetaId != null) {
                val db = RecetaDatabase.getDatabase(this)
                lifecycleScope.launch {
                    val recetaOriginal = db.recetaDao().obtenerRecetaPorId(recetaId!!)
                    val nombreOriginal = recetaOriginal?.nombre ?: return@launch
                    val correoAutor = recetaOriginal.creadorCorreo

                    // Buscar en Firestore por nombre + correo
                    coleccion
                        .whereEqualTo("nombre", nombreOriginal)
                        .whereEqualTo("correoAutor", correoAutor)
                        .get()
                        .addOnSuccessListener { result ->
                            for (doc in result) {
                                coleccion.document(doc.id)
                                    .update(recetaMap as Map<String, Any>)
                                    .addOnSuccessListener {
                                        Toast.makeText(this@AgregarRecetaActivity, "✅ Receta actualizada", Toast.LENGTH_SHORT).show()
                                        finish()
                                    }
                                    .addOnFailureListener {
                                        Toast.makeText(this@AgregarRecetaActivity, "Error al actualizar receta", Toast.LENGTH_SHORT).show()
                                    }
                            }
                        }
                }
            } else {
                // Modo agregar (original)
                coleccion.add(recetaMap)
                    .addOnSuccessListener {
                        Toast.makeText(this, "✅ Receta guardada", Toast.LENGTH_SHORT).show()
                        IngredientesPasosRepository.ingredientes.clear()
                        IngredientesPasosRepository.pasos.clear()
                        progressBar.visibility = View.GONE
                        finish()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Error al guardar receta: ${e.message}", Toast.LENGTH_LONG).show()
                        progressBar.visibility = View.GONE
                    }
            }

        }

        if (imagenesLocales.isEmpty()) {
            finalizar()
            return
        }

        for (archivo in imagenesLocales) {
            CloudinaryUploader.subirImagen(archivo) { url ->
                if (url != null) {
                    imagenesSubidas.add(url)
                }
                subidas++
                if (subidas == imagenesLocales.size) {
                    Log.d("Cloudinary", " Todas las imágenes procesadas")
                    finalizar()
                }
            }
        }

        // Timeout por si se quedan colgadas
        Handler(Looper.getMainLooper()).postDelayed({
            if (subidas < imagenesLocales.size) {
                Log.e("Cloudinary", " Timeout: no todas subieron, continuando...")
                finalizar()
            }
        }, 10000) // 10 segundos
    }


    private fun subirImagenACloudinary(file: File, callback: (String?) -> Unit) {
        val cloudName = "dbtbcgzna" // tu cloud name
        val uploadPreset = "recetas_preset" // tu upload preset

        val requestBody = MultipartBody.Builder().setType(MultipartBody.FORM)
            .addFormDataPart("file", file.name, file.asRequestBody("image/*".toMediaType()))
            .addFormDataPart("upload_preset", uploadPreset)
            .build()

        val request = Request.Builder()
            .url("https://api.cloudinary.com/v1_1/$cloudName/image/upload")
            .post(requestBody)
            .build()

        OkHttpClient().newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                e.printStackTrace()
                runOnUiThread { callback(null) }
            }

            override fun onResponse(call: Call, response: Response) {
                response.body?.string()?.let { bodyString ->
                    try {
                        val json = JSONObject(bodyString)
                        val url = json.getString("secure_url")
                        runOnUiThread { callback(url) }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        runOnUiThread { callback(null) }
                    }
                } ?: runOnUiThread { callback(null) }
            }
        })
    }


    private fun mostrarBottomSheetOpciones() {
        val view = layoutInflater.inflate(R.layout.bottom_sheet_imagen, null)
        val dialog = BottomSheetDialog(this)
        dialog.setContentView(view)

        val opcionFoto = view.findViewById<TextView>(R.id.opcionFoto)
        val opcionGaleria = view.findViewById<TextView>(R.id.opcionGaleria)
        val opcionVideo = view.findViewById<TextView>(R.id.opcionVideo)
        val opcionEliminar = view.findViewById<TextView>(R.id.opcionEliminar)
        val opcionCancelar = view.findViewById<TextView>(R.id.opcionCancelar)

        opcionFoto?.setOnClickListener {
            dialog.dismiss()
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            startActivityForResult(intent, REQUEST_CAMARA)
        }

        opcionGaleria?.setOnClickListener {
            dialog.dismiss()
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
            startActivityForResult(Intent.createChooser(intent, "Selecciona imágenes"), REQUEST_GALERIA)
        }

        opcionVideo?.setOnClickListener {
            dialog.dismiss()
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Video.Media.EXTERNAL_CONTENT_URI)
            intent.type = "video/*"
            startActivityForResult(intent, REQUEST_VIDEO)
        }

        opcionEliminar?.setOnClickListener {
            dialog.dismiss()
            imagenesSeleccionadas.clear()
            videoSeleccionado = null

            carruselImagenes.visibility = View.GONE
            indicadorView.visibility = View.GONE
            fondoDecorativo.visibility = View.VISIBLE
            videoVistaPrevia.stopPlayback()
            videoVistaPrevia.visibility = View.GONE

            Toast.makeText(this, "Media eliminada", Toast.LENGTH_SHORT).show()
        }

        opcionCancelar?.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == Activity.RESULT_OK && data != null) {
            if (requestCode == REQUEST_GALERIA || requestCode == REQUEST_CAMARA) {
                imagenesSeleccionadas.clear()

                if (requestCode == REQUEST_GALERIA && data.clipData != null) {
                    val count = data.clipData!!.itemCount
                    for (i in 0 until count) {
                        val uri = data.clipData!!.getItemAt(i).uri
                        guardarUriComoArchivoInterno(uri)?.let {
                            imagenesSeleccionadas.add(it)
                        }
                    }
                } else if (data.data != null) {
                    val uri = data.data!!
                    val ruta = guardarUriComoArchivoInterno(uri)
                    if (ruta != null) {
                        imagenesSeleccionadas.add(ruta)
                    }
                }

                if (imagenesSeleccionadas.isNotEmpty()) {
                    carruselImagenes.adapter = CarruselImagenAdapter(imagenesSeleccionadas)

                    carruselImagenes.setPageTransformer { page, position ->
                        val scale = 0.85f + (1 - abs(position)) * 0.15f
                        page.scaleX = scale
                        page.scaleY = scale
                        page.alpha = 0.5f + (1 - abs(position)) * 0.5f
                    }

                    carruselImagenes.visibility = View.VISIBLE
                    fondoDecorativo.visibility = View.GONE
                    indicadorView.setViewPager2(carruselImagenes)
                    indicadorView.visibility = View.VISIBLE

                    videoSeleccionado = null
                    videoVistaPrevia.stopPlayback()
                    videoVistaPrevia.visibility = View.GONE
                }

            } else if (requestCode == REQUEST_VIDEO) {
                val uri = data.data
                if (uri != null) {
                    videoSeleccionado = uri.toString()
                    videoVistaPrevia.setVideoURI(uri)
                    videoVistaPrevia.visibility = View.VISIBLE
                    videoVistaPrevia.start()

                    imagenesSeleccionadas.clear()
                    carruselImagenes.visibility = View.GONE
                    indicadorView.visibility = View.GONE
                    fondoDecorativo.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun guardarUriComoArchivoInterno(uri: Uri): String? {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val nombreArchivo = System.currentTimeMillis().toString() + ".jpg"
            val archivoDestino = File(filesDir, nombreArchivo)
            val outputStream = FileOutputStream(archivoDestino)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()
            archivoDestino.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
