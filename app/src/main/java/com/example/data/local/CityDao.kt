package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CityDao {
    @Query("SELECT * FROM favorite_cities ORDER BY addedAt DESC")
    fun getFavoriteCities(): Flow<List<CityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavoriteCity(city: CityEntity)

    @Query("DELETE FROM favorite_cities WHERE id = :id")
    suspend fun deleteFavoriteCityById(id: Long)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_cities WHERE id = :id)")
    fun isFavorite(id: Long): Flow<Boolean>
}
