package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PoetEntity::class,
        CategoryEntity::class,
        PoemEntity::class,
        VerseEntity::class,
        FavoriteEntity::class,
        FaalHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class GanjoorDatabase : RoomDatabase() {
    abstract fun ganjoorDao(): GanjoorDao

    companion object {
        @Volatile
        private var INSTANCE: GanjoorDatabase? = null

        fun getInstance(context: Context): GanjoorDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GanjoorDatabase::class.java,
                    "ganjoor_offline.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
