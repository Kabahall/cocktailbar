package com.example.cocktailbar

import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "cocktails")
data class Cocktail(
    @PrimaryKey(autoGenerate = true)
    val id: Long,
    val name: String,
    val imageUrl: String,
    val instructions: String
)