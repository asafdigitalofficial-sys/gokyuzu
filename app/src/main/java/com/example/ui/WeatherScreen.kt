package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.CityEntity

// Representation for mapping weather codes
data class WeatherVisuals(
    val title: String,
    val icon: ImageVector,
    val iconColor: Color,
    val backgroundBrush: Brush
)

fun getWeatherVisuals(code: Int): WeatherVisuals {
    return when (code) {
        // Clear Sky - Sophisticated Deep Cobalt Space Gradient
        0, 1 -> WeatherVisuals(
            title = "Açık Gökyüzü",
            icon = Icons.Default.WbSunny,
            iconColor = Color(0xFF22D3EE), // Cyan-400 glow
            backgroundBrush = Brush.verticalGradient(
                colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF0F172A))
            )
        )
        // Partly Cloudy - Deep Obsidian Blue
        2, 3 -> WeatherVisuals(
            title = "Parçalı Bulutlu",
            icon = Icons.Default.Cloud,
            iconColor = Color(0xFF67E8F9), // Light Cyan
            backgroundBrush = Brush.verticalGradient(
                colors = listOf(Color(0xFF020617), Color(0xFF0F172A), Color(0xFF1E293B))
            )
        )
        // Fog/Cloudy - Sophisticated Onyx/Slate
        45, 48 -> WeatherVisuals(
            title = "Sisli Havalar",
            icon = Icons.Default.Cloud,
            iconColor = Color(0xFF94A3B8), // Metal slate
            backgroundBrush = Brush.verticalGradient(
                colors = listOf(Color(0xFF090D16), Color(0xFF1E293B))
            )
        )
        // Rain/Drizzle
        51, 53, 55, 61, 63 -> WeatherVisuals(
            title = "Hafif Yağışlı",
            icon = Icons.Default.WaterDrop,
            iconColor = Color(0xFF22D3EE),
            backgroundBrush = Brush.verticalGradient(
                colors = listOf(Color(0xFF0F172A), Color(0xFF1E1B4B))
            )
        )
        // Heavy Showers
        65, 80, 81, 82 -> WeatherVisuals(
            title = "Sağanak Yağış",
            icon = Icons.Default.WaterDrop,
            iconColor = Color(0xFF38BDF8),
            backgroundBrush = Brush.verticalGradient(
                colors = listOf(Color(0xFF020617), Color(0xFF0F172A))
            )
        )
        // Snow - Cold Frosted Obsidian
        71, 73, 75, 77, 85, 86 -> WeatherVisuals(
            title = "Kar Yağışlı",
            icon = Icons.Default.AcUnit,
            iconColor = Color(0xFFE2E8F0),
            backgroundBrush = Brush.verticalGradient(
                colors = listOf(Color(0xFF020617), Color(0xFF1E293B))
            )
        )
        // Thunderstorm
        95, 96, 99 -> WeatherVisuals(
            title = "Gök Gürültülü",
            icon = Icons.Default.FlashOn,
            iconColor = Color(0xFFFBBF24), // Amber warning
            backgroundBrush = Brush.verticalGradient(
                colors = listOf(Color(0xFF020617), Color(0xFF111827))
            )
        )
        else -> WeatherVisuals(
            title = "Bulutlu",
            icon = Icons.Default.Cloud,
            iconColor = Color(0xFF94A3B8),
            backgroundBrush = Brush.verticalGradient(
                colors = listOf(Color(0xFF0F172A), Color(0xFF1E1B4B))
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    viewModel: WeatherViewModel,
    modifier: Modifier = Modifier
) {
    val selectedCity by viewModel.selectedCity.collectAsStateWithLifecycle()
    val weatherUiState by viewModel.weatherUiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val isSearching by viewModel.isSearching.collectAsStateWithLifecycle()
    val favoriteCities by viewModel.favoriteCities.collectAsStateWithLifecycle()

    val keyboardController = LocalSoftwareKeyboardController.current

    val currentVisuals = remember(weatherUiState) {
        when (val state = weatherUiState) {
            is WeatherUiState.Success -> getWeatherVisuals(state.forecast.currentCode)
            else -> getWeatherVisuals(0)
        }
    }

    val quickCities = listOf(
        viewModel.defaultIstanbul,
        CityEntity(2988507, "Ankara", 39.9334, 32.8597, "Türkiye", "Ankara"),
        CityEntity(311046, "İzmir", 38.4192, 27.1287, "Türkiye", "İzmir"),
        CityEntity(323786, "Antalya", 36.8841, 30.7056, "Türkiye", "Antalya"),
        CityEntity(750269, "Bursa", 40.1826, 29.0662, "Türkiye", "Bursa"),
        CityEntity(738647, "Trabzon", 41.0027, 39.7168, "Türkiye", "Trabzon")
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(currentVisuals.backgroundBrush)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // App Brand Header mimicking luxury dark theme layout
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "GökYüzü",
                        tint = Color(0xFF22D3EE),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "GökYüzü",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF1F5F9),
                            modifier = Modifier.testTag("app_title")
                        )
                        Text(
                            text = "Sofistike Hava Durumu",
                            fontSize = 11.sp,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }

                IconButton(
                    onClick = { viewModel.refreshWeather() },
                    modifier = Modifier
                        .background(Color(0xFF1E293B), CircleShape)
                        .size(36.dp)
                        .testTag("refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Yenile",
                        tint = Color(0xFFF1F5F9),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Search input field with Obsidian glass looks
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.searchCity(it) },
                placeholder = { Text("Şehir ara (Örn: Paris, Tokyo...)", color = Color(0xFF64748B)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Ara", tint = Color(0xFF22D3EE)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color(0xFFF1F5F9),
                    unfocusedTextColor = Color(0xFFCBD5E0),
                    focusedContainerColor = Color(0xFF0F172A).copy(alpha = 0.8f),
                    unfocusedContainerColor = Color(0xFF1E293B).copy(alpha = 0.5f),
                    focusedBorderColor = Color(0xFF22D3EE).copy(alpha = 0.8f),
                    unfocusedBorderColor = Color(0xFF334155),
                    cursorColor = Color(0xFF22D3EE)
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() }),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("city_search_input")
            )

            // Dynamic search results dropdown
            AnimatedVisibility(
                visible = searchResults.isNotEmpty(),
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                    border = BorderStroke(1.dp, Color(0xFF1E293B)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .testTag("search_results_container")
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        searchResults.forEach { city ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.selectCity(city)
                                        keyboardController?.hide()
                                    }
                                    .padding(vertical = 12.dp, horizontal = 12.dp)
                            ) {
                                Text(
                                    text = "${city.name}, ${city.admin1 ?: ""}",
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFF1F5F9),
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = city.country ?: "",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 12.sp
                                )
                            }
                            HorizontalDivider(color = Color(0xFF1E293B))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = if (favoriteCities.isNotEmpty()) "FAVORİLERİM & KEŞFET" else "HIZLI KEŞFET",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF94A3B8),
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(favoriteCities) { city ->
                    val isSelected = selectedCity.id == city.id
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFF22D3EE).copy(alpha = 0.2f) else Color(0xFF1E293B).copy(alpha = 0.4f)
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) Color(0xFF22D3EE).copy(alpha = 0.6f) else Color(0xFF334155).copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .clickable { viewModel.selectCity(city) }
                            .testTag("fav_city_${city.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Favori",
                                tint = Color(0xFF22D3EE),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = city.name,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFF1F5F9),
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                items(quickCities.filter { q -> favoriteCities.none { it.id == q.id } }) { city ->
                    val isSelected = selectedCity.id == city.id
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFF22D3EE).copy(alpha = 0.2f) else Color(0xFF1E293B).copy(alpha = 0.4f)
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) Color(0xFF22D3EE).copy(alpha = 0.5f) else Color(0xFF334155).copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .clickable { viewModel.selectCity(city) }
                            .testTag("quick_city_${city.id}")
                    ) {
                        Text(
                            text = city.name,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFCBD5E0),
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Crossfade(targetState = weatherUiState) { state ->
                when (state) {
                    is WeatherUiState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("loading_view"),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Color(0xFF22D3EE))
                        }
                    }
                    is WeatherUiState.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                                .testTag("error_view"),
                            contentAlignment = Alignment.Center
                        ) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B).copy(alpha = 0.6f)),
                                border = BorderStroke(1.dp, Color(0xFF334155).copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ErrorOutline,
                                        contentDescription = "Hata",
                                        tint = Color(0xFFEF4444),
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = state.message,
                                        color = Color(0xFFF1F5F9),
                                        textAlign = TextAlign.Center,
                                        fontSize = 15.sp
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Button(
                                        onClick = { viewModel.refreshWeather() },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22D3EE)),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Tekrar Dene", color = Color(0xFF0F172A), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                    is WeatherUiState.Success -> {
                        WeatherSuccessLayout(
                            city = selectedCity,
                            data = state.forecast,
                            isFav = favoriteCities.any { it.id == selectedCity.id },
                            onToggleFav = { viewModel.toggleFavorite(selectedCity) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WeatherSuccessLayout(
    city: CityEntity,
    data: WeatherDetailedData,
    isFav: Boolean,
    onToggleFav: () -> Unit
) {
    val visuals = remember(data.currentCode) { getWeatherVisuals(data.currentCode) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("weather_success_layout")
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Main Active Weather Panel with beautiful gradient elements and drop-shadow styling
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A).copy(alpha = 0.5f)),
                border = BorderStroke(1.dp, Color(0xFF334155).copy(alpha = 0.5f)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .testTag("current_weather_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header layout: City Name + Favorite Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = Color(0xFF22D3EE),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = city.name,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFF1F5F9)
                                )
                            }
                            if (!city.admin1.isNullOrEmpty() || !city.country.isNullOrEmpty()) {
                                Text(
                                    text = "${city.admin1 ?: ""}, ${city.country ?: ""}",
                                    fontSize = 12.sp,
                                    color = Color(0xFF94A3B8)
                                )
                            }
                        }

                        IconButton(
                            onClick = onToggleFav,
                            modifier = Modifier
                                .background(Color(0xFF1E293B).copy(alpha = 0.6f), CircleShape)
                                .size(36.dp)
                                .testTag("favorite_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = "Favoriye Ekle",
                                tint = if (isFav) Color(0xFFFFD166) else Color(0xFF94A3B8),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Simulated Radial Neon Ambient Glow (Drop Shadow) from HTML specification
                    Box(
                        modifier = Modifier.size(130.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Spacer(
                            modifier = Modifier
                                .size(110.dp)
                                .background(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            visuals.iconColor.copy(alpha = 0.3f),
                                            Color.Transparent
                                        )
                                    ),
                                    shape = CircleShape
                                )
                        )
                        Icon(
                            imageVector = visuals.icon,
                            contentDescription = visuals.title,
                            tint = visuals.iconColor,
                            modifier = Modifier
                                .size(88.dp)
                                .testTag("current_weather_icon")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Giant active temperature with tiny cyan degree indicator
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "${data.currentTemp.toInt()}",
                            fontSize = 80.sp,
                            fontWeight = FontWeight.Light,
                            color = Color(0xFFF1F5F9),
                            modifier = Modifier.testTag("current_temp_text")
                        )
                        Text(
                            text = "°",
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Light,
                            color = Color(0xFF22D3EE),
                            modifier = Modifier.padding(top = 10.dp)
                        )
                    }

                    // Condition Label Design Chip
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B).copy(alpha = 0.6f)),
                        border = BorderStroke(1.dp, Color(0xFF334155).copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(50.dp)
                    ) {
                        Text(
                            text = visuals.title,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFCBD5E0),
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // High & Low indicators
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Y: ${data.dailyItems.firstOrNull()?.tempMax?.toInt() ?: 24}°",
                            fontSize = 13.sp,
                            color = Color(0xFF94A3B8)
                        )
                        Text(
                            text = "D: ${data.dailyItems.firstOrNull()?.tempMin?.toInt() ?: 18}°",
                            fontSize = 13.sp,
                            color = Color(0xFF64748B)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Sophisticated glass stats bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        WeatherDetailBadge(
                            icon = Icons.Default.Opacity,
                            label = "Nem",
                            value = "%${data.currentHumidity}"
                        )
                        WeatherDetailBadge(
                            icon = Icons.Default.Air,
                            label = "Rüzgar",
                            value = "${data.currentWindSpeed.toInt()} km/s"
                        )
                        WeatherDetailBadge(
                            icon = Icons.Default.WbSunny,
                            label = "UV ind.",
                            value = data.uvIndex.toString()
                        )
                    }
                }
            }
        }

        // Sunrise & Sunset Glass Panel
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B).copy(alpha = 0.3f)),
                border = BorderStroke(1.dp, Color(0xFF334155).copy(alpha = 0.3f)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.WbTwilight,
                            contentDescription = "Gün Doğumu",
                            tint = Color(0xFFFFD166),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Gün Doğumu", fontSize = 11.sp, color = Color(0xFF94A3B8))
                            Text(data.sunrise, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF1F5F9))
                        }
                    }

                    VerticalDivider(
                        color = Color(0xFF334155).copy(alpha = 0.5f),
                        modifier = Modifier.height(30.dp)
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.WbTwilight,
                            contentDescription = "Gün Batımı",
                            tint = Color(0xFFF6AD55),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Gün Batımı", fontSize = 11.sp, color = Color(0xFF94A3B8))
                            Text(data.sunset, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF1F5F9))
                        }
                    }
                }
            }
        }

        // Hourly Updates Row
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "SAATLİK TAHMİN",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = Color(0xFF94A3B8),
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 10.dp, start = 4.dp)
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hourly_forecast_row")
                ) {
                    items(data.hourlyItems) { hour ->
                        val hrVisuals = remember(hour.code) { getWeatherVisuals(hour.code) }
                        val isHighlighted = hour == data.hourlyItems.firstOrNull()
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isHighlighted) Color(0xFF22D3EE).copy(alpha = 0.2f) else Color(0xFF1E293B).copy(alpha = 0.4f)
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isHighlighted) Color(0xFF22D3EE).copy(alpha = 0.5f) else Color(0xFF334155).copy(alpha = 0.4f)
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.width(72.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(vertical = 12.dp)
                                    .fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = hour.time,
                                    fontSize = 11.sp,
                                    color = if (isHighlighted) Color(0xFF22D3EE) else Color(0xFF94A3B8)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Icon(
                                    imageVector = hrVisuals.icon,
                                    contentDescription = hrVisuals.title,
                                    tint = hrVisuals.iconColor,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "${hour.temp.toInt()}°",
                                    fontSize = 15.sp,
                                    color = Color(0xFFF1F5F9),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // 7-day Daily Forecast Glass list style
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp, start = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .background(Color(0xFF6366F1).copy(alpha = 0.15f), RoundedCornerShape(6.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = "Takvim",
                            tint = Color(0xFF818CF8),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = "7 GÜNLÜK TAHMİN",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8),
                        letterSpacing = 1.sp
                    )
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A).copy(alpha = 0.6f)),
                    border = BorderStroke(1.dp, Color(0xFF1E293B)),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("daily_forecast_list")
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        data.dailyItems.forEachIndexed { idx, day ->
                            val dayVisuals = remember(day.code) { getWeatherVisuals(day.code) }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Day Title & Date
                                Column(modifier = Modifier.weight(1.1f)) {
                                    Text(
                                        text = day.date,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFF1F5F9),
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = day.dateRaw,
                                        color = Color(0xFF64748B),
                                        fontSize = 11.sp
                                    )
                                }

                                // Icon representing weather state
                                Row(
                                    modifier = Modifier.weight(1.1f),
                                    horizontalArrangement = Arrangement.Start,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = dayVisuals.icon,
                                        contentDescription = dayVisuals.title,
                                        tint = dayVisuals.iconColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = dayVisuals.title,
                                        fontSize = 12.sp,
                                        color = Color(0xFF94A3B8)
                                    )
                                }

                                // Interactive temperature distribution visualizer
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(100.dp))
                                        .background(Color(0xFF1E293B))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(0.6f)
                                            .align(Alignment.Center)
                                            .background(Color(0xFF22D3EE), RoundedCornerShape(100.dp))
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                // Min Max temps aligned
                                Row(
                                    modifier = Modifier.weight(0.9f),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${day.tempMax.toInt()}°",
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFF1F5F9),
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${day.tempMin.toInt()}°",
                                        color = Color(0xFF64748B),
                                        fontSize = 13.sp
                                    )
                                }
                            }

                            if (idx < data.dailyItems.lastIndex) {
                                HorizontalDivider(color = Color(0xFF1E293B).copy(alpha = 0.5f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeatherDetailBadge(
    icon: ImageVector,
    label: String,
    value: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A).copy(alpha = 0.6f)),
        border = BorderStroke(1.dp, Color(0xFF1E293B)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.width(92.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(vertical = 12.dp)
                .fillMaxWidth()
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color(0xFF22D3EE),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                color = Color(0xFF64748B)
            )
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF1F5F9)
            )
        }
    }
}
