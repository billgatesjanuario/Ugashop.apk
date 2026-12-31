package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PostedProductEntity::class,
        CartEntryEntity::class,
        FavoriteEntity::class,
        UserPrefsEntity::class,
    ],
    version = 4,
    exportSchema = false,
)
abstract class UgashopDatabase : RoomDatabase() {
    abstract fun ugashopDao(): UgashopDao

    companion object {
        @Volatile
        private var INSTANCE: UgashopDatabase? = null

        fun getInstance(context: Context): UgashopDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    UgashopDatabase::class.java,
                    "ugashop_local.db",
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
