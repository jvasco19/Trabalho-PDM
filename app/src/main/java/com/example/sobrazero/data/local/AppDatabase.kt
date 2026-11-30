package com.example.sobrazero.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/** Base de dados local */
@Database(entities = [PantryItem::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun pantryDao(): PantryDao

    companion object {
        // A base de dados (só existe uma, partilhada por todos os ecrãs)
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            // Se já existe, devolve a mesma
            val existing = instance
            if (existing != null) {
                return existing
            }

            // Se não existe, cria e guarda para as próximas vezes
            val database = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "sobrazero.db"
            ).build()
            instance = database
            return database
        }
    }
}