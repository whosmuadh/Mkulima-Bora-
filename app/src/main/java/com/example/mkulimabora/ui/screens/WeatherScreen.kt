package com.example.mkulimabora.ui.screens

import android.annotation.SuppressLint
import android.location.Geocoder
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mkulimabora.data.UserPrefs
import com.example.mkulimabora.network.MkulimaAIService
import com.example.mkulimabora.ui.theme.*
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.accompanist.permissions.*
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun WeatherScreen() {
    var weatherData by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var locationName by remember { mutableStateOf("Fetching location...") }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val locationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    val userPrefs = remember { UserPrefs(context) }
    
    val locationPermissionState = rememberPermissionState(
        android.Manifest.permission.ACCESS_COARSE_LOCATION
    )

    @SuppressLint("MissingPermission")
    fun fetchWeatherForCurrentLocation() {
        isLoading = true
        if (locationPermissionState.status.isGranted) {
            locationClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
                .addOnSuccessListener { location ->
                    if (location != null) {
                        scope.launch {
                            try {
                                val geocoder = Geocoder(context, Locale.getDefault())
                                @Suppress("DEPRECATION")
                                val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                                val city = addresses?.firstOrNull()?.locality ?: "Current Location"
                                locationName = city
                                userPrefs.saveUserLocation(city)
                                
                                val result = MkulimaAIService.getWeatherData(city)
                                weatherData = result.getOrDefault("Weather insights currently unavailable.")
                            } catch (e: Exception) {
                                locationName = "Current Location"
                                // Fallback to raw coordinates if geocoding fails
                                val result = MkulimaAIService.getWeatherData("${location.latitude},${location.longitude}")
                                weatherData = result.getOrDefault("Weather insights currently unavailable.")
                            }
                            isLoading = false
                        }
                    } else {
                        locationName = "Location unavailable"
                        isLoading = false
                    }
                }
                .addOnFailureListener {
                    locationName = "Error fetching location"
                    isLoading = false
                }
        } else {
            locationPermissionState.launchPermissionRequest()
            isLoading = false
        }
    }

    LaunchedEffect(locationPermissionState.status.isGranted) {
        if (locationPermissionState.status.isGranted) {
            fetchWeatherForCurrentLocation()
        } else {
            locationPermissionState.launchPermissionRequest()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(PrimaryGreenDark, PrimaryGreenMid)))
    ) {
        // Header
        Column(modifier = Modifier.padding(24.dp)) {
            Text("Weather Hub", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(locationName, color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
            }
        }

        Card(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Predictive Insights", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    IconButton(onClick = { fetchWeatherForCurrentLocation() }) {
                        Icon(Icons.Default.Refresh, "Refresh", tint = PrimaryGreen)
                    }
                }

                Spacer(Modifier.height(16.dp))

                if (isLoading) {
                    Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = PrimaryGreen)
                    }
                } else {
                    weatherData?.let { data ->
                        MarkdownText(text = data, color = MaterialTheme.colorScheme.onSurface)
                    }
                }

                Spacer(Modifier.height(24.dp))
                
                // Tips Section
                Text("Why follow weather advice?", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PrimaryGreenDark)
                Spacer(Modifier.height(8.dp))
                WeatherTip("💧 Save Water", "Irrigate only when needed based on rain patterns.")
                WeatherTip("🧪 Spraying", "Avoid pesticide spray during windy or rainy days.")
                WeatherTip("🚜 Labour", "Plan weeding and tilling when the soil is at the right moisture.")
            }
        }
    }
}

@Composable
fun WeatherTip(title: String, desc: String) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Text(desc, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
