package com.example.cats.data.database

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.cats.data.database.dao.CatDao
import com.example.cats.data.database.entity.CatEntity
import com.example.cats.utils.Constants.CATS_TAG

@Database(
    entities = [CatEntity::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun catDao(): CatDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Log.d(CATS_TAG, "📱 DATABASE: Creating database instance")
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "cats_database"
                )
                    .fallbackToDestructiveMigration(true) // For development - recreates DB on schema change
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            Log.d(CATS_TAG, "✅ DATABASE: Database created successfully")
                        }

                        override fun onDestructiveMigration(db: SupportSQLiteDatabase) {
                            super.onDestructiveMigration(db)
                            Log.d(
                                CATS_TAG,
                                "🗑️ DATABASE: Destructive migration performed - old data cleared"
                            )
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
