package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.ChecklistItemEntity
import com.example.data.model.CountryGuideEntity
import com.example.data.model.UniversityEntity

@Database(
    entities = [
        UniversityEntity::class,
        CountryGuideEntity::class,
        ChecklistItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class UniAtlasDatabase : RoomDatabase() {
    abstract fun uniAtlasDao(): UniAtlasDao

    companion object {
        @Volatile
        private var INSTANCE: UniAtlasDatabase? = null

        fun getInstance(context: Context): UniAtlasDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    UniAtlasDatabase::class.java,
                    "uniatlas_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
