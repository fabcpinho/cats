package com.example.cats.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.cats.data.database.converters.BreedConverters
import com.example.cats.data.database.dao.CatDao
import com.example.cats.data.database.entity.CatEntity

@Database(
    entities = [CatEntity::class],
    version = 5,
    exportSchema = false
)
@TypeConverters(BreedConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun catDao(): CatDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "cats_database"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(object : Callback() {

                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
