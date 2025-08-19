package com.example.cocinafacil

object IngredientesPasosRepository {
    var ingredientes = mutableListOf<String>()
    var pasos = mutableListOf<String>()



    fun limpiar() {
        ingredientes.clear()
        pasos.clear()
    }
}