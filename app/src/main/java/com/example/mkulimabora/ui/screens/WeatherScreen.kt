package com.example.mkulimabora.ui.screens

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mkulimabora.network.MkulimaAIService
import com.example.mkulimabora.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun WeatherScreen() {
    var weatherData by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var location by remember { mutableStateOf("Nairobi, Kenya") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        val result = MkulimaAIService.getWeatherData(location)
        weatherData = result.getOrDefault("Weather insights currently unavailable.")
        isLoading = false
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
                Text(location, color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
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
                    IconButton(onClick = { 
                        isLoading = true
                        scope.launch {
                            val result = MkulimaAIService.getWeatherData(location)
                            weatherData = result.getOrDefault("Weather insights currently unavailable.")
                            isLoading = false
                        }
                    }) {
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
                        // Simple Markdown-like display of AI weather advice
                        data.split("\n").forEach { line ->
                            if (line.isNotBlank()) {
                                Text(
                                    line,
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    style = MaterialTheme.typography.bodyMedium,
                                    lineHeight = 22.sp
                                )
                            }
                        }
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
