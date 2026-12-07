package com.ecoplant.app.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PlantDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(plant: PlantEntity)

    @Query("SELECT * FROM favorite_plants ORDER BY id DESC")
    suspend fun getAllFavorites(): List<PlantEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_plants WHERE name = :plantName)")
    suspend fun isFavorite(plantName: String): Boolean

    @Delete
    suspend fun deleteFavorite(plant: PlantEntity)
}
