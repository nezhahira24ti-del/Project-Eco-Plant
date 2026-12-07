package com.ecoplant.app.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [PlantEntity::class], version = 1, exportSchema = false)
abstract class EcoPlantDatabase : RoomDatabase() {

    abstract fun plantDao(): PlantDao

    companion object {
        @Volatile
        private var INSTANCE: EcoPlantDatabase? = null

        fun getDatabase(context: Context): EcoPlantDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    EcoPlantDatabase::class.java,
                    "ecoplant_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
