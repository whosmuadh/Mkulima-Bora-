package com.example.mkulimabora

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.mkulimabora.data.UserPrefs
import com.example.mkulimabora.ui.screens.*
import com.example.mkulimabora.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

/**
 * The main activity of the Mkulima Bora application.
 * Sets up the theme and the main app container with navigation.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val userPrefs = remember { UserPrefs(context) }
            val isDark by userPrefs.isDarkMode.collectAsState(initial = false)
            MkulimaBoraTheme(darkTheme = isDark) {
                MainApp(userPrefs, isDark)
            }
        }
    }
}

/**
 * Data class representing a bottom navigation item.
 */
data class BottomNavItem(val route: String, val icon: ImageVector, val label: String)

/**
 * The main composable of the app, handling navigation and bottom bar UI.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp(userPrefs: UserPrefs, isDark: Boolean) {
    val auth = remember { FirebaseAuth.getInstance() }
    var firebaseUser by remember { mutableStateOf(auth.currentUser) }
    
    // Sync UI with Firebase Auth state
    LaunchedEffect(auth) {
        auth.addAuthStateListener { 
            firebaseUser = it.currentUser
        }
    }

    val isLoggedIn = firebaseUser != null
    val profileImageUri by userPrefs.profileImageUri.collectAsState(initial = null)
    val userName by userPrefs.userName.collectAsState(initial = "Farmer")
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination?.route
    val scope = rememberCoroutineScope()

    val bottomNavItems = listOf(
        BottomNavItem("home", Icons.Default.Home, "Home"),
        BottomNavItem("marketplace", Icons.Default.People, "Community"),
        BottomNavItem("ai", Icons.Default.AutoAwesome, "AI"),
        BottomNavItem("weather", Icons.Default.Cloud, "Weather"),
        BottomNavItem("history", Icons.Default.History, "History"),
        BottomNavItem("profile", Icons.Default.Person, "Profile"),
    )

    val bottomNavRoutes = bottomNavItems.map { it.route }
    val showBottomNav = currentDestination in bottomNavRoutes

    Scaffold(
        bottomBar = {
            if (showBottomNav) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 8.dp) {
                    bottomNavItems.forEach { item ->
                        val selected = currentDestination == item.route
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal) },
                            selected = selected,
                            onClick = {
                                if (currentDestination != item.route) {
                                    navController.navigate(item.route) {
                                        popUpTo("home") { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PrimaryGreen,
                                selectedTextColor = PrimaryGreen,
                                indicatorColor = GreenBg,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        )
                    }
                }
            }
        },
        topBar = {
            if (showBottomNav) {
                TopAppBar(
                    title = {
                        when (currentDestination) {
                            "home" -> Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🌿", style = MaterialTheme.typography.titleLarge)
                                Text(" Mkulima Bora", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
                            }
                            "marketplace" -> Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("👨‍🌾", style = MaterialTheme.typography.titleMedium)
                                Text("  Community Feed", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            }
                            "ai" -> Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🤖", style = MaterialTheme.typography.titleMedium)
                                Text("  Mkulima AI", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            }
                            "scan" -> Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🔬", style = MaterialTheme.typography.titleMedium)
                                Text("  Plant Doctor", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            }
                            "profile" -> Text("My Profile", fontWeight = FontWeight.Bold)
                            else -> Text("Mkulima Bora", fontWeight = FontWeight.Bold)
                        }
                    },
                    actions = {
                        if (currentDestination == "home") {
                            IconButton(onClick = { navController.navigate("settings") }) {
                                Icon(Icons.Default.Settings, contentDescription = "Settings")
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = if (isLoggedIn) "home" else "splash",
            modifier = Modifier.padding(innerPadding),
        ) {
            composable("splash") {
                SplashScreen {
                    navController.navigate("login") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            }
            composable("login") {
                LoginScreen(
                    onLoginSuccess = {
                        navController.navigate("home") { popUpTo("login") { inclusive = true } }
                    },
                    onNavigateToRegister = {
                        navController.navigate("register")
                    },
                )
            }
            composable("register") {
                RegisterScreen(
                    onRegisterSuccess = {
                        navController.navigate("home") { popUpTo("register") { inclusive = true } }
                    },
                    onNavigateToLogin = {
                        navController.popBackStack()
                    },
                )
            }
            composable("home") {
                HomeScreen(
                    userName = userName,
                    onNavigateToScan = { navController.navigate("scan") },
                    onNavigateToAI = { navController.navigate("ai") },
                    onNavigateToRecords = { navController.navigate("records") },
                    onNavigateToCrops = { navController.navigate("crops") },
                    onNavigateToMarket = { navController.navigate("marketplace") },
                )
            }
            composable("marketplace") {
                MarketplaceScreen(
                    onNavigateToCheckout = { name, price ->
                        navController.navigate("checkout/${name.replace("/", "-").replace(" ", "_")}/${price.ifBlank { "0" }}")
                    },
                )
            }
            composable(
                "checkout/{name}/{price}",
                arguments = listOf(
                    navArgument("name") { type = NavType.StringType },
                    navArgument("price") { type = NavType.StringType },
                ),
            ) { back ->
                CheckoutScreen(
                    productName = back.arguments?.getString("name")?.replace("_", " ") ?: "",
                    price = back.arguments?.getString("price") ?: "",
                    onBack = { navController.popBackStack() },
                )
            }
            composable("ai") { AIScreen(onBack = { navController.popBackStack() }) }
            composable("history") { HistoryScreen() }
            composable("scan") { DiseaseScanScreen(onBack = { navController.popBackStack() }) }
            composable("profile") {
                ProfileScreen(
                    currentImageUri = profileImageUri,
                    onImageSelected = { uri -> scope.launch { userPrefs.saveProfileImage(uri) } },
                    onLogout = {
                        navController.navigate("login") { popUpTo(0) { inclusive = true } }
                    },
                )
            }
            composable("settings") {
                SettingsScreen(
                    isDark = isDark,
                    onToggleDark = { scope.launch { userPrefs.saveDarkMode(it) } },
                    onBack = { navController.popBackStack() },
                )
            }
            composable("weather") { WeatherScreen() }
            composable("community") { CommunityScreen() }
            composable("crops") { CropManagementScreen(onBack = { navController.popBackStack() }) }
            composable("records") { RecordsScreen(onBack = { navController.popBackStack() }) }
        }
    }
}
