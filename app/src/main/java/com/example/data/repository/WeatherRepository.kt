package com.example.data.repository

import com.example.data.api.GeocodingResult
import com.example.data.api.WeatherResponse
import com.example.data.api.WeatherService
import com.example.data.local.CityDao
import com.example.data.local.CityEntity
import kotlinx.coroutines.flow.Flow

class WeatherRepository(
    private val apiService: WeatherService,
    private val cityDao: CityDao
) {
    val favoriteCities: Flow<List<CityEntity>> = cityDao.getFavoriteCities()

    suspend fun searchCity(query: String): List<GeocodingResult> {
        val response = apiService.searchCity(name = query)
        return response.results ?: emptyList()
    }

    suspend fun getForecast(latitude: Double, longitude: Double): WeatherResponse {
        return apiService.getForecast(latitude = latitude, longitude = longitude)
    }

    suspend fun addFavoriteCity(city: CityEntity) {
        cityDao.insertFavoriteCity(city)
    }

    suspend fun removeFavoriteCityById(id: Long) {
        cityDao.deleteFavoriteCityById(id)
    }

    fun isFavorite(id: Long): Flow<Boolean> {
        return cityDao.isFavorite(id)
    }
}
