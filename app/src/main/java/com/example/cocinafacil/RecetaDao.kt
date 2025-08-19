package com.example.cocinafacil

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface RecetaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertarReceta(receta: Receta)

    @Query("SELECT * FROM recetas ORDER BY id DESC")
    fun obtenerTodasLasRecetas(): LiveData<List<Receta>>

    @Update
    suspend fun actualizarReceta(receta: Receta)

    @Query("SELECT * FROM recetas WHERE id = :id")
    suspend fun obtenerRecetaPorId(id: Int): Receta?

    @Query("SELECT * FROM recetas")
    suspend fun obtenerTodasLasRecetasSinLive(): List<Receta>
    @Delete
    fun eliminarReceta(receta: Receta)
    @Query("DELETE FROM recetas WHERE nombre = :nombre")
    fun eliminarRecetaPorNombre(nombre: String)

    @Query("SELECT * FROM recetas WHERE nombre = :nombre LIMIT 1")
    fun obtenerRecetaPorNombre(nombre: String): Receta?

}
