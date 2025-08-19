package com.example.cocinafacil

import android.util.Log
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.File
import java.io.IOException

object CloudinaryUploader {
    private const val CLOUD_NAME = "dbtbcgzna"
    private const val UPLOAD_PRESET = "recetas_preset"

    private val client = OkHttpClient()

    fun subirImagen(
        archivo: File,
        onResultado: (String?) -> Unit
    ) {
        Log.d("Cloudinary", "Subiendo ${archivo.name}")

        val requestBody = MultipartBody.Builder().setType(MultipartBody.FORM)
            .addFormDataPart("file", archivo.name, archivo.asRequestBody("image/*".toMediaType()))
            .addFormDataPart("upload_preset", UPLOAD_PRESET)
            .build()

        val request = Request.Builder()
            .url("https://api.cloudinary.com/v1_1/$CLOUD_NAME/image/upload")
            .post(requestBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e("Cloudinary", " Error al subir: ${e.message}", e)
                onResultado(null)
            }

            override fun onResponse(call: Call, response: Response) {
                val respuesta = response.body?.string()
                Log.d("Cloudinary", " Respuesta: $respuesta")
                if (!respuesta.isNullOrEmpty()) {
                    val json = JSONObject(respuesta)
                    val url = json.optString("secure_url", null)
                    onResultado(url)
                } else {
                    onResultado(null)
                }
            }
        })
    }
}
