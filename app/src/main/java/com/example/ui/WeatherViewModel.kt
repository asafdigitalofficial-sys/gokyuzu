package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.api.WeatherResponse
import com.example.data.local.CityEntity
import com.example.data.repository.WeatherRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.DayOfWeek
import java.util.Locale

sealed interface WeatherUiState {
    object Loading : WeatherUiState
    data class Success(val forecast: WeatherDetailedData) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

data class WeatherDetailedData(
    val currentTemp: Double,
    val currentCode: Int,
    val currentHumidity: Int,
    val currentWindSpeed: Double,
    val uvIndex: Double,
    val sunrise: String,
    val sunset: String,
    val hourlyItems: List<HourlyItem>,
    val dailyItems: List<DailyItem>
)

data class HourlyItem(
    val time: String,
    val temp: Double,
    val code: Int
)

data class DailyItem(
    val date: String,
    val dateRaw: String,
    val tempMax: Double,
    val tempMin: Double,
    val code: Int
)

class WeatherViewModel(private val repository: WeatherRepository) : ViewModel() {

    // Default to Istanbul
    val defaultIstanbul = CityEntity(
        id = 745044,
        name = "İstanbul",
        latitude = 41.0138,
        longitude = 28.9795,
        country = "Türkiye",
        admin1 = "İstanbul"
    )

    private val _selectedCity = MutableStateFlow<CityEntity>(defaultIstanbul)
    val selectedCity: StateFlow<CityEntity> = _selectedCity.asStateFlow()

    private val _weatherUiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val weatherUiState: StateFlow<WeatherUiState> = _weatherUiState.asStateFlow()

    // Search query and search results
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<CityEntity>>(emptyList())
    val searchResults: StateFlow<List<CityEntity>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    // Favorites list (Room)
    val favoriteCities: StateFlow<List<CityEntity>> = repository.favoriteCities
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        // Fetch weather for the default selected city
        fetchWeatherForSelectedCity()
    }

    fun selectCity(city: CityEntity) {
        _selectedCity.value = city
        _isSearching.value = false
        _searchQuery.value = ""
        _searchResults.value = emptyList()
        fetchWeatherForSelectedCity()
    }

    fun searchCity(query: String) {
        _searchQuery.value = query
        if (query.trim().length < 2) {
            _searchResults.value = emptyList()
            return
        }

        viewModelScope.launch {
            _isSearching.value = true
            try {
                val results = repository.searchCity(query)
                _searchResults.value = results.map { d ->
                    CityEntity(
                        id = d.id,
                        name = d.name,
                        latitude = d.latitude,
                        longitude = d.longitude,
                        country = d.country,
                        admin1 = d.admin1
                    )
                }
            } catch (e: Exception) {
                // Ignore search error or keep previous results
            } finally {
                _isSearching.value = false
            }
        }
    }

    fun toggleFavorite(city: CityEntity) {
        viewModelScope.launch {
            val isFav = favoriteCities.value.any { it.id == city.id }
            if (isFav) {
                repository.removeFavoriteCityById(city.id)
            } else {
                repository.addFavoriteCity(city)
            }
        }
    }

    fun refreshWeather() {
        fetchWeatherForSelectedCity()
    }

    private fun fetchWeatherForSelectedCity() {
        val city = _selectedCity.value
        viewModelScope.launch {
            _weatherUiState.value = WeatherUiState.Loading
            try {
                val response = repository.getForecast(city.latitude, city.longitude)
                val detailedData = parseWeatherResponse(response)
                _weatherUiState.value = WeatherUiState.Success(detailedData)
            } catch (e: Exception) {
                _weatherUiState.value = WeatherUiState.Error(
                    e.localizedMessage ?: "Hava durumu bilgisi yüklenirken sorun oluştu. İnternet bağlantınızı kontrol edip tekrar deneyin."
                )
            }
        }
    }

    private fun parseWeatherResponse(response: WeatherResponse): WeatherDetailedData {
        // Find current hour index to get the approximate current temperature, code etc.
        val currentHourStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:00"))
        var currentIndex = response.hourly.time.indexOfFirst { it.startsWith(currentHourStr) }
        if (currentIndex == -1) {
            currentIndex = 0
        }

        val currentTemp = response.hourly.temperature2m.getOrElse(currentIndex) { 20.0 }
        val currentCode = response.hourly.weatherCode.getOrElse(currentIndex) { 0 }
        val currentHumidity = response.hourly.relativeHumidity2m.getOrElse(currentIndex) { 50 }
        val currentWindSpeed = response.hourly.windSpeed10m.getOrElse(currentIndex) { 10.0 }

        // UV Index
        val uvIndex = response.daily.uvIndexMax?.getOrNull(0) ?: 4.0

        // Sunrise / Sunset
        val rawSunrise = response.daily.sunrise?.getOrNull(0)
        val sunrise = if (rawSunrise != null && rawSunrise.contains("T")) {
            rawSunrise.substringAfter("T")
        } else {
            "05:30"
        }

        val rawSunset = response.daily.sunset?.getOrNull(0)
        val sunset = if (rawSunset != null && rawSunset.contains("T")) {
            rawSunset.substringAfter("T")
        } else {
            "20:15"
        }

        // Gather next 24 hours
        val hourlyItems = mutableListOf<HourlyItem>()
        val startHourIdx = currentIndex
        for (i in 0 until 24) {
            val targetIdx = startHourIdx + i
            if (targetIdx < response.hourly.time.size) {
                val rawTime = response.hourly.time[targetIdx]
                val formattedTime = if (rawTime.contains("T")) {
                    rawTime.substringAfter("T")
                } else {
                    rawTime
                }
                hourlyItems.add(
                    HourlyItem(
                        time = formattedTime,
                        temp = response.hourly.temperature2m[targetIdx],
                        code = response.hourly.weatherCode[targetIdx]
                    )
                )
            }
        }

        // Gather 7 days
        val dailyItems = mutableListOf<DailyItem>()
        for (i in 0 until response.daily.time.size) {
            val rawDate = response.daily.time[i] // e.g., "2026-06-12"
            val localDate = LocalDate.parse(rawDate)
            val dayOfWeekTurkish = when (localDate.dayOfWeek) {
                DayOfWeek.MONDAY -> "Pazartesi"
                DayOfWeek.TUESDAY -> "Salı"
                DayOfWeek.WEDNESDAY -> "Çarşamba"
                DayOfWeek.THURSDAY -> "Perşembe"
                DayOfWeek.FRIDAY -> "Cuma"
                DayOfWeek.SATURDAY -> "Cumartesi"
                DayOfWeek.SUNDAY -> "Pazar"
                null -> ""
            }

            // Month/day formatting, e.g., 12.06
            val formatter = DateTimeFormatter.ofPattern("dd.MM")
            val formattedRaw = localDate.format(formatter)

            dailyItems.add(
                DailyItem(
                    date = if (localDate == LocalDate.now()) "Bugün" else dayOfWeekTurkish,
                    dateRaw = formattedRaw,
                    tempMax = response.daily.temperature2mMax[i],
                    tempMin = response.daily.temperature2mMin[i],
                    code = response.daily.weatherCode[i]
                )
            )
        }

        return WeatherDetailedData(
            currentTemp = currentTemp,
            currentCode = currentCode,
            currentHumidity = currentHumidity,
            currentWindSpeed = currentWindSpeed,
            uvIndex = uvIndex,
            sunrise = sunrise,
            sunset = sunset,
            hourlyItems = hourlyItems,
            dailyItems = dailyItems
        )
    }
}

class WeatherViewModelFactory(private val repository: WeatherRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WeatherViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WeatherViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
