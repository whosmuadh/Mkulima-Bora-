package com.example.mkulimabora.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mkulimabora.ui.theme.*

data class ProduceItem(val emoji: String, val name: String, val location: String, val price: String, val unit: String, val badge: String = "")
data class MarketPrice(val emoji: String, val crop: String, val market: String, val price: String, val change: String, val isUp: Boolean)
data class QuickAction(val icon: ImageVector, val label: String, val bgColor: Color, val iconColor: Color)

@Composable
fun HomeScreen(
    userName: String = "Farmer",
    onNavigateToScan: () -> Unit,
    onNavigateToAI: () -> Unit,
    onNavigateToRecords: () -> Unit,
    onNavigateToCrops: () -> Unit,
    onNavigateToMarket: () -> Unit
) {
    val produce = listOf(
        ProduceItem("🥚", "Quality Eggs", "Kiambu", "Ksh 360", "/ crate", "Fresh"),
        ProduceItem("🍉", "Watermelons", "Kibwezi", "Ksh 30", "/ kg", "Ready"),
        ProduceItem("🥬", "Kale (Sukuma)", "Nakuru", "Ksh 25", "/ kg", "Organic"),
        ProduceItem("🥔", "Irish Potatoes", "Meru", "Ksh 4,000", "/ bag"),
        ProduceItem("🥭", "Dried Mangoes", "Makueni", "Ksh 1", "/ gram"),
        ProduceItem("🌰", "Macadamia Nuts", "Murang'a", "Ksh 100", "/ kg")
    )

    val prices = listOf(
        MarketPrice("🥬", "Kale (Sukuma)", "Wakulima Market", "Ksh 25/kg", "↑ +8%", true),
        MarketPrice("🍅", "Tomatoes", "City Market, NBI", "Ksh 80/kg", "↓ -5%", false),
        MarketPrice("🌽", "Maize", "Eldoret Market", "Ksh 45/kg", "↑ +3%", true),
        MarketPrice("🥔", "Irish Potatoes", "Nyeri Market", "Ksh 55/kg", "↑ +2%", true),
        MarketPrice("🧅", "Onions", "Mombasa Road", "Ksh 60/kg", "↓ -2%", false)
    )

    val quickActions = listOf(
        QuickAction(Icons.Default.Store, "Marketplace", AmberBg, AmberPrimary),
        QuickAction(Icons.Default.BarChart, "Prices", BlueBg, BluePrimary),
        QuickAction(Icons.Default.Grass, "My Crops", GreenBg, PrimaryGreenLight),
        QuickAction(Icons.Default.CameraAlt, "Plant Scan", TealBg, TealPrimary)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Hero
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(PrimaryGreenDark, PrimaryGreen, PrimaryGreenLight)))
                .padding(20.dp)
        ) {
            Column {
                Text("Good morning,", color = Color.White.copy(alpha = 0.75f), fontSize = 13.sp)
                Text(userName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                Spacer(Modifier.height(4.dp))
                Text("Kenya's #1 Digital Farming Hub 🌾", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onNavigateToMarket,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Browse Market", color = PrimaryGreenDark, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                    OutlinedButton(
                        onClick = onNavigateToAI,
                        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.6f)),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Ask AI", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                }
            }
        }

        // Quick actions
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            quickActions.forEachIndexed { i, action ->
                val onClick = when (i) {
                    0 -> onNavigateToMarket
                    1 -> onNavigateToRecords
                    2 -> onNavigateToCrops
                    3 -> onNavigateToScan
                    else -> ({})
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable(onClick = onClick)) {
                    Box(
                        modifier = Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(action.bgColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(action.icon, contentDescription = action.label, tint = action.iconColor, modifier = Modifier.size(26.dp))
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(action.label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
                }
            }
        }

        // Weather strip
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
            colors = CardDefaults.cardColors(containerColor = GreenBg),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, PrimaryGreenMid.copy(alpha = 0.3f))
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Nairobi, KE", fontWeight = FontWeight.SemiBold, color = PrimaryGreenDark, fontSize = 14.sp)
                    Text("Light rain · Good for planting 🌱", color = PrimaryGreenLight, fontSize = 12.sp)
                    Text("Humidity 72% · Wind 14 km/h", color = PrimaryGreenLight, fontSize = 11.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("🌦️", fontSize = 32.sp)
                    Text("22°C", fontWeight = FontWeight.Bold, color = PrimaryGreenDark, fontSize = 22.sp)
                }
            }
        }

        // AI Banner
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp).clickable(onClick = onNavigateToAI),
            colors = CardDefaults.cardColors(containerColor = PrimaryGreenDark),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(46.dp).background(Color.White.copy(alpha = 0.15f), CircleShape), contentAlignment = Alignment.Center) {
                    Text("🤖", fontSize = 22.sp)
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Mkulima AI Assistant", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                    Text("Ask about crop diseases, prices, planting tips & more", color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp)
                }
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.White.copy(alpha = 0.6f))
            }
        }

        // Plant scan banner
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp).clickable(onClick = onNavigateToScan),
            colors = CardDefaults.cardColors(containerColor = TealBg),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.3f))
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(46.dp).background(TealPrimary.copy(alpha = 0.15f), CircleShape), contentAlignment = Alignment.Center) {
                    Text("🔬", fontSize = 22.sp)
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Plant Doctor", fontWeight = FontWeight.Bold, color = TealPrimary, fontSize = 14.sp)
                    Text("Scan a plant photo to detect diseases instantly", color = TealPrimary.copy(alpha = 0.8f), fontSize = 12.sp)
                }
                Icon(Icons.Default.CameraAlt, contentDescription = null, tint = TealPrimary)
            }
        }

        // Featured Produce
        SectionHeader(title = "Featured Produce", onSeeAll = onNavigateToMarket)
        LazyRow(contentPadding = PaddingValues(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(produce) { item ->
                ProduceCard(item)
            }
        }

        // Live Market Prices
        SectionHeader(title = "Live Market Prices", onSeeAll = {})
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            elevation = CardDefaults.cardElevation(1.dp)
        ) {
            prices.forEachIndexed { i, price ->
                PriceRow(price)
                if (i < prices.size - 1) HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun SectionHeader(title: String, onSeeAll: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleSmall)
        TextButton(onClick = onSeeAll, contentPadding = PaddingValues(0.dp)) {
            Text("View all →", color = PrimaryGreen, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun ProduceCard(item: ProduceItem) {
    Card(
        modifier = Modifier.width(148.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().height(90.dp).background(GreenBg),
            contentAlignment = Alignment.Center
        ) {
            Text(item.emoji, fontSize = 40.sp)
            if (item.badge.isNotBlank()) {
                Box(modifier = Modifier.align(Alignment.TopStart).padding(8.dp).background(PrimaryGreen, RoundedCornerShape(6.dp)).padding(horizontal = 6.dp, vertical = 2.dp)) {
                    Text(item.badge, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Column(modifier = Modifier.padding(10.dp)) {
            Text(item.name, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(11.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(item.location, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(6.dp))
            Text(item.price, fontWeight = FontWeight.Bold, color = PrimaryGreen, fontSize = 13.sp)
            Text(item.unit, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun PriceRow(price: MarketPrice) {
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(price.emoji, fontSize = 22.sp)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(price.crop, fontWeight = FontWeight.Medium, fontSize = 13.sp)
            Text(price.market, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(price.price, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(price.change, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = if (price.isUp) TealPrimary else RedPrimary)
        }
    }
}
