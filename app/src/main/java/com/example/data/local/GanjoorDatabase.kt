package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        PoetEntity::class,
        CategoryEntity::class,
        PoemEntity::class,
        VerseEntity::class,
        FavoriteEntity::class,
        FaalHistoryEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class GanjoorDatabase : RoomDatabase() {
    abstract fun ganjoorDao(): GanjoorDao

    companion object {
        @Volatile
        private var INSTANCE: GanjoorDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE poets ADD COLUMN gdbDownloadUrl TEXT")
                db.execSQL("ALTER TABLE poets ADD COLUMN gdbSizeBytes INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE poets ADD COLUMN remotePubDate TEXT")
                db.execSQL("ALTER TABLE poets ADD COLUMN installedPubDate TEXT")
                db.execSQL("ALTER TABLE poets ADD COLUMN localAvatarPath TEXT")
            }
        }

        fun getInstance(context: Context): GanjoorDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GanjoorDatabase::class.java,
                    "ganjoor_offline.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigrationOnDowngrade(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
