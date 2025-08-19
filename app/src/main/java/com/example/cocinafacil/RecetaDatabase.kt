package com.example.cocinafacil

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters


@Database(entities = [Receta::class], version = 2)
@TypeConverters(Converters::class)
abstract class RecetaDatabase : RoomDatabase() {
    abstract fun recetaDao(): RecetaDao

    companion object {
        @Volatile
        private var INSTANCE: RecetaDatabase? = null

        fun getDatabase(context: Context): RecetaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RecetaDatabase::class.java,
                    "recetas.db"
                )
                    .fallbackToDestructiveMigration() // ✅ Esto borra y recrea si hay cambios de versión
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
