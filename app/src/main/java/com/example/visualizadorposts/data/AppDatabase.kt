package com.example.visualizadorposts.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

//Base de datos de Room
@Database(entities = [PostEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun postDao(): PostDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
            Instancia de la base de datos
         */
        fun getInstance(context: Context): AppDatabase {
            //NOs asegurames de que solo se pueda instancia una sola vez
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "post_database"
                ).build()
                INSTANCE = instance
                //devuoelve la isntancia creada
                instance
            }
        }
    }
}
