package com.example.cocinafacil

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters

@Entity(tableName = "recetas")
@TypeConverters(Converters::class)
data class Receta(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,

    val nombre: String = "",
    val ingredientes: String = "",
    val pasos: String = "",
    val categoria: String = "",

    val imagenes: List<String> = emptyList(),
    val videoUrl: String? = null,

    val calificacion: Float = 0f,
    val numeroCalificaciones: Int = 0,
    var esFavorita: Boolean = false,
    var descargada: Boolean = false,

    val creadorCorreo: String = "",
    val correoAutor: String = ""
)
