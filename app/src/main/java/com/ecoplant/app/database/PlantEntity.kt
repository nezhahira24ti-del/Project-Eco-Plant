package com.ecoplant.app.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_plants")
data class PlantEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val description: String,
    val imageUrl: String,
    val latinName: String,
    val category: String,
    val benefits: String,
    val careTips: String
)
