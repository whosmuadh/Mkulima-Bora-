package com.example.mkulimabora.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mkulimabora.data.FirestoreService
import com.example.mkulimabora.ui.theme.PrimaryGreen
import com.example.mkulimabora.ui.theme.PrimaryGreenDark
import java.text.SimpleDateFormat
import java.util.*

/**
 * Screen displaying the history of AI plant diagnoses.
 */
@Composable
fun HistoryScreen() {
    var history by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        history = FirestoreService.getScanHistory()
        isLoading = false
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "AI Diagnosis History", 
            fontWeight = FontWeight.Bold, 
            fontSize = 20.sp, 
            color = PrimaryGreenDark
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryGreen)
            }
        } else if (history.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No scan history found.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(history) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            val diagnosis = item["diagnosis"] as? String ?: ""
                            Text(
                                text = "Diagnosis:", 
                                fontWeight = FontWeight.Bold, 
                                fontSize = 12.sp, 
                                color = PrimaryGreen
                            )
                            Text(text = diagnosis, fontSize = 14.sp, maxLines = 3)
                            
                            val ts = item["timestamp"] as? Long ?: 0L
                            val date = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(ts))
                            Text(
                                text = date, 
                                fontSize = 10.sp, 
                                color = MaterialTheme.colorScheme.onSurfaceVariant, 
                                modifier = Modifier.align(Alignment.End)
                            )
                        }
                    }
                }
            }
        }
    }
}
