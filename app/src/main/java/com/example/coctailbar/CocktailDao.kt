package com.example.cocktailbar

import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao
interface CocktailDao {

    @Query("SELECT * FROM cocktails ORDER BY name ASC")
    fun getAll(): Flow<List<Cocktail>>

    @Query("SELECT * FROM cocktails WHERE id = :id")
    suspend fun getById(id: String): Cocktail?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cocktail: Cocktail)

    @Delete
    suspend fun delete(cocktail: Cocktail)

    @Query("DELETE FROM cocktails WHERE id = :id")
    suspend fun deleteById(id: Long)
    @Query("SELECT COUNT(*) FROM cocktails WHERE id = :id")
    suspend fun isFavorite(id: Long): Boolean
}