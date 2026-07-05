package com.example.mkulimabora.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.mkulimabora.network.WeatherRetrofitClient
import com.example.mkulimabora.ui.theme.PrimaryGreenDark
import com.example.mkulimabora.ui.theme.PrimaryGreenMid
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.accompanist.permissions.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun WeatherScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val locationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    
    var temperature by remember { mutableStateOf<Double?>(null) }
    var weatherCode by remember { mutableStateOf<Int?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val permissionState = rememberPermissionState(android.Manifest.permission.ACCESS_COARSE_LOCATION)

    @SuppressLint("MissingPermission")
    fun fetchWeather() {
        if (!permissionState.status.isGranted) return
        
        isLoading = true
        locationClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
            .addOnSuccessListener { location ->
                if (location != null) {
                    scope.launch {
                        try {
                            val response = WeatherRetrofitClient.service.getCurrentWeather(location.latitude, location.longitude)
                            temperature = response.current_weather.temperature
                            weatherCode = response.current_weather.weathercode
                            errorMsg = null
                        } catch (e: Exception) {
                            errorMsg = "Failed to fetch weather: ${e.localizedMessage}"
                        } finally {
                            isLoading = false
                        }
                    }
                } else {
                    errorMsg = "Location unavailable. Please enable GPS."
                    isLoading = false
                }
            }
            .addOnFailureListener {
                errorMsg = "Error getting location: ${it.localizedMessage}"
                isLoading = false
            }
    }

    LaunchedEffect(permissionState.status.isGranted) {
        if (permissionState.status.isGranted) {
            fetchWeather()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(PrimaryGreenDark, PrimaryGreenMid))),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (!permissionState.status.isGranted) {
            Button(onClick = { permissionState.launchPermissionRequest() }) {
                Text("Grant Location Permission")
            }
        } else if (isLoading) {
            CircularProgressIndicator(color = Color.White)
            Spacer(Modifier.height(16.dp))
            Text("Fetching Today's Forecast...", color = Color.White)
        } else if (errorMsg != null) {
            Text(errorMsg!!, color = Color.White, modifier = Modifier.padding(16.dp))
            Button(onClick = { fetchWeather() }) { Text("Retry") }
        } else {
            Card(
                modifier = Modifier.padding(24.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f))
            ) {
                Column(
                    modifier = Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Today's Weather", fontSize = 18.sp, color = Color.Gray)
                    Spacer(Modifier.height(8.dp))
                    Text("${temperature ?: "--"}°C", fontSize = 48.sp, fontWeight = FontWeight.Bold)
                    
                    val (condition, task) = when (weatherCode) {
                        0 -> "Sunny" to "Ideal for solar drying crops or tilling the land."
                        1, 2, 3 -> "Partly Cloudy" to "Good for weeding or applying top-dress fertilizer."
                        45, 48 -> "Foggy" to "Visibility is low. Focus on indoor tool maintenance."
                        51, 53, 55, 61, 63, 65, 80, 81, 82 -> "Rainy" to "Do not spray pesticides. Great time for transplanting seedlings."
                        71, 73, 75, 77, 85, 86 -> "Snowy" to "Protect sensitive crops from the cold."
                        95, 96, 99 -> "Thunderstorm" to "Stay safe indoors. Avoid using metal farm tools."
                        else -> "Unknown" to "Observe the sky before starting any major farm work."
                    }

                    Spacer(Modifier.height(16.dp))
                    Text(condition, fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = PrimaryGreenDark)
                    Spacer(Modifier.height(24.dp))
                    Divider()
                    Spacer(Modifier.height(24.dp))
                    Text("Recommended Task:", fontWeight = FontWeight.Bold, color = Color.Black)
                    Text(task, textAlign = androidx.compose.ui.text.style.TextAlign.Center, color = Color.DarkGray)
                    
                    Spacer(Modifier.height(32.dp))
                    Button(onClick = { fetchWeather() }, colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreenMid)) {
                        Text("Refresh")
                    }
                }
            }
        }
    }
}
