package com.example.cocinafacil

data class RecetaRemota(
    val nombre: String = "",
    val ingredientes: Any? = null,
    val pasos: Any? = null,
    val categoria: String = "",
    val imagenes: List<String> = emptyList(),
    val videoUrl: String? = null,
    val calificacion: Double = 0.0,
    val numeroCalificaciones: Int = 0,
    val correoAutor: String = ""
) {
    fun toReceta(): Receta {
        val ingredientesStr = when (ingredientes) {
            is String -> ingredientes
            is List<*> -> ingredientes.filterIsInstance<String>().joinToString("\n")
            else -> ""
        }

        val pasosStr = when (pasos) {
            is String -> pasos
            is List<*> -> pasos.filterIsInstance<String>().joinToString("\n")
            else -> ""
        }

        return Receta(
            nombre = nombre,
            ingredientes = ingredientesStr,
            pasos = pasosStr,
            categoria = categoria,
            imagenes = imagenes,
            videoUrl = videoUrl,
            calificacion = calificacion.toFloat(),
            numeroCalificaciones = numeroCalificaciones,
            correoAutor = correoAutor,
            creadorCorreo = correoAutor
        )
    }
}
