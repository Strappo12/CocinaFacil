package com.example.cocinafacil.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

object FileUtils {
    fun copiarImagenDesdeUri(context: Context, uri: Uri): String? {
        try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            val nombreArchivo = "imagen_${System.currentTimeMillis()}.jpg"
            val archivoDestino = File(context.filesDir, nombreArchivo)
            val outputStream = FileOutputStream(archivoDestino)

            inputStream?.copyTo(outputStream)

            inputStream?.close()
            outputStream.close()

            return archivoDestino.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }
}
