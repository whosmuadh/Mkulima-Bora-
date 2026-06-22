package com.example.mkulimabora.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mkulimabora.data.FirestoreService
import com.example.mkulimabora.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

// ── SPLASH ───────────────────────────────────────────────────────────────────
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    LaunchedEffect(Unit) { kotlinx.coroutines.delay(2000); onFinished() }
    Box(
        modifier = Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(PrimaryGreenDark, PrimaryGreen, PrimaryGreenMid))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🌿", fontSize = 72.sp)
            Spacer(Modifier.height(16.dp))
            Text("Mkulima Bora", fontWeight = FontWeight.ExtraBold, fontSize = 32.sp, color = Color.White)
            Text("Digital Farming Hub", color = Color.White.copy(alpha = 0.75f), fontSize = 15.sp)
            Spacer(Modifier.height(40.dp))
            CircularProgressIndicator(color = Color.White.copy(alpha = 0.7f), strokeWidth = 2.dp, modifier = Modifier.size(28.dp))
        }
        Text("Kenya's #1 Farm Platform",
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 36.dp),
            color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
    }
}

// ── LOGIN ────────────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(onLoginSuccess: () -> Unit, onNavigateToRegister: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    
    val context = LocalContext.current
    val auth = remember { FirebaseAuth.getInstance() }
    val focusManager = LocalFocusManager.current

    val isFormValid = email.contains("@") && password.length >= 6

    Box(modifier = Modifier.fillMaxSize()) {
        // Top Background
        Box(modifier = Modifier.fillMaxWidth().height(300.dp)
            .background(Brush.verticalGradient(listOf(PrimaryGreenDark, PrimaryGreen))))
        
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(70.dp))
            
            // Header
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🌿", fontSize = 56.sp)
                Text("Mkulima Bora", fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, color = Color.White)
                Text("Your Smart Farming Partner", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
            }
            
            Spacer(Modifier.height(40.dp))
            
            // Login Card
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(6.dp)
            ) {
                Column(modifier = Modifier.padding(28.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Welcome Back", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = PrimaryGreenDark)
                    
                    OutlinedTextField(
                        value = email, 
                        onValueChange = { email = it },
                        modifier = Modifier.fillMaxWidth(), 
                        label = { Text("Email Address") },
                        leadingIcon = { Icon(Icons.Default.Email, null, tint = PrimaryGreen) },
                        shape = RoundedCornerShape(14.dp), 
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryGreen)
                    )
                    
                    OutlinedTextField(
                        value = password, 
                        onValueChange = { password = it },
                        modifier = Modifier.fillMaxWidth(), 
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, null, tint = PrimaryGreen) },
                        trailingIcon = { 
                            IconButton(onClick = { showPass = !showPass }) {
                                Icon(if (showPass) Icons.Default.VisibilityOff else Icons.Default.Visibility, null, tint = PrimaryGreen) 
                            } 
                        },
                        visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                        shape = RoundedCornerShape(14.dp), 
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryGreen)
                    )
                    
                    Spacer(Modifier.height(8.dp))
                    
                    Button(
                        onClick = { 
                            if (!isFormValid) {
                                Toast.makeText(context, "Please enter a valid email and 6+ char password", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            loading = true
                            auth.signInWithEmailAndPassword(email.trim(), password)
                                .addOnSuccessListener { 
                                    loading = false
                                    onLoginSuccess() 
                                }
                                .addOnFailureListener { e ->
                                    loading = false
                                    val errorMsg = when {
                                        e.message?.contains("user-not-found") == true -> "Account not found. Please register."
                                        e.message?.contains("wrong-password") == true -> "Incorrect password."
                                        else -> "Login failed: ${e.localizedMessage}"
                                    }
                                    Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
                                }
                        },
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        shape = RoundedCornerShape(14.dp), 
                        enabled = !loading
                    ) {
                        if (loading) CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
                        else Text("Sign In", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    
                    TextButton(onClick = { /* TODO: Forgot pass */ }, modifier = Modifier.fillMaxWidth()) {
                        Text("Forgot Password?", color = PrimaryGreen, fontWeight = FontWeight.Medium)
                    }
                }
            }
            
            Spacer(Modifier.height(24.dp))
            
            // Social Login Divider
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 40.dp), verticalAlignment = Alignment.CenterVertically) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = Color.Gray.copy(alpha = 0.3f))
                Text(" OR ", modifier = Modifier.padding(horizontal = 16.dp), color = Color.Gray, fontSize = 12.sp)
                HorizontalDivider(modifier = Modifier.weight(1f), color = Color.Gray.copy(alpha = 0.3f))
            }
            
            Spacer(Modifier.height(24.dp))
            
            // Google Sign In (UI Only for now as per request)
            OutlinedButton(
                onClick = { Toast.makeText(context, "Google Sign-In coming soon!", Toast.LENGTH_SHORT).show() },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(54.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.4f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Black)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("G ", fontWeight = FontWeight.ExtraBold, color = Color(0xFF4285F4), fontSize = 20.sp)
                    Text("Sign in with Google", fontWeight = FontWeight.Medium)
                }
            }
            
            Spacer(Modifier.height(16.dp))
            
            // Guest Access
            TextButton(
                onClick = onLoginSuccess, // Temporary guest bypass
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Continue as Guest", color = PrimaryGreenDark, fontWeight = FontWeight.SemiBold)
            }
            
            Spacer(Modifier.height(30.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Text("Don't have an account? ", color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(onClick = onNavigateToRegister, contentPadding = PaddingValues(0.dp)) {
                    Text("Register", color = PrimaryGreen, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(40.dp))
        }
        
        // Loading Overlay
        if (loading) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.1f)).clickable(enabled = false) {})
        }
    }
}

// ── REGISTER ─────────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(onRegisterSuccess: () -> Unit, onNavigateToLogin: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var farmType by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val auth = remember { FirebaseAuth.getInstance() }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Box(modifier = Modifier.fillMaxWidth()
            .background(Brush.verticalGradient(listOf(PrimaryGreenDark, PrimaryGreen)))
            .padding(vertical = 32.dp, horizontal = 24.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("🌱", fontSize = 48.sp)
                Text("Create Account", fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = Color.White)
                Text("Join thousands of farmers today", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
            }
        }
        
        Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            OutlinedTextField(value = name, onValueChange = { name = it }, modifier = Modifier.fillMaxWidth(),
                label = { Text("Full Name") }, leadingIcon = { Icon(Icons.Default.Person, null, tint = PrimaryGreen) },
                shape = RoundedCornerShape(14.dp), singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryGreen))
                
            OutlinedTextField(value = email, onValueChange = { email = it }, modifier = Modifier.fillMaxWidth(),
                label = { Text("Email Address") }, leadingIcon = { Icon(Icons.Default.Email, null, tint = PrimaryGreen) },
                shape = RoundedCornerShape(14.dp), singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryGreen))
                
            OutlinedTextField(value = location, onValueChange = { location = it }, modifier = Modifier.fillMaxWidth(),
                label = { Text("County / Location") }, leadingIcon = { Icon(Icons.Default.LocationOn, null, tint = PrimaryGreen) },
                shape = RoundedCornerShape(14.dp), singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryGreen))
                
            OutlinedTextField(value = farmType, onValueChange = { farmType = it }, modifier = Modifier.fillMaxWidth(),
                label = { Text("Farm Category (e.g. Poultry, Maize)") }, leadingIcon = { Icon(Icons.Default.Grass, null, tint = PrimaryGreen) },
                shape = RoundedCornerShape(14.dp), singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryGreen))
                
            OutlinedTextField(value = password, onValueChange = { password = it }, modifier = Modifier.fillMaxWidth(),
                label = { Text("Password (min 6 characters)") }, leadingIcon = { Icon(Icons.Default.Lock, null, tint = PrimaryGreen) },
                trailingIcon = { IconButton(onClick = { showPass = !showPass }) {
                    Icon(if (showPass) Icons.Default.VisibilityOff else Icons.Default.Visibility, null, tint = PrimaryGreen) } },
                visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                shape = RoundedCornerShape(14.dp), singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryGreen))
            
            Spacer(Modifier.height(12.dp))
            
            Button(
                onClick = {
                    if (email.isBlank() || password.length < 6 || name.isBlank()) {
                        Toast.makeText(context, "Please fill all fields (password min 6 chars)", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    loading = true
                    auth.createUserWithEmailAndPassword(email.trim(), password)
                        .addOnSuccessListener {
                            scope.launch {
                                try {
                                    FirestoreService.saveUserProfile(name, farmType, location)
                                    loading = false
                                    onRegisterSuccess()
                                } catch (e: Exception) {
                                    loading = false
                                    Toast.makeText(context, "Auth success, but profile save failed: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                    onRegisterSuccess() // Still proceed
                                }
                            }
                        }
                        .addOnFailureListener { e ->
                            loading = false
                            Toast.makeText(context, "Registration failed: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                        }
                },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                shape = RoundedCornerShape(14.dp), 
                enabled = !loading
            ) {
                if (loading) CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
                else Text("Create Account", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Text("Already have an account? ", color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(onClick = onNavigateToLogin, contentPadding = PaddingValues(0.dp)) {
                    Text("Sign In", color = PrimaryGreen, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(30.dp))
        }
    }
}

// ── CHECKOUT ─────────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(productName: String, price: String, onBack: () -> Unit) {
    var qty by remember { mutableIntStateOf(1) }
    var payMethod by remember { mutableStateOf("M-Pesa") }
    var ordered by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Checkout", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface))
        }
    ) { pad ->
        if (ordered) {
            Box(modifier = Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                    Text("✅", fontSize = 72.sp)
                    Spacer(Modifier.height(16.dp))
                    Text("Order Placed!", fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = PrimaryGreen)
                    Spacer(Modifier.height(8.dp))
                    Text("Your order for $productName has been placed.\nThe farmer will contact you shortly.",
                        textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(24.dp))
                    Button(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        shape = RoundedCornerShape(12.dp)) { Text("Back to Feed") }
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Card(colors = CardDefaults.cardColors(containerColor = GreenBg), shape = RoundedCornerShape(14.dp)) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("🛒", fontSize = 32.sp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(productName, fontWeight = FontWeight.Bold)
                            if (price.isNotBlank()) Text(price, color = PrimaryGreen, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Text("Quantity", fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    IconButton(onClick = { if (qty > 1) qty-- },
                        modifier = Modifier.size(40.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)) {
                        Icon(Icons.Default.Remove, null) }
                    Text("$qty", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    IconButton(onClick = { qty++ },
                        modifier = Modifier.size(40.dp).background(PrimaryGreen, CircleShape)) {
                        Icon(Icons.Default.Add, null, tint = Color.White) }
                }
                Text("Payment Method", fontWeight = FontWeight.SemiBold)
                listOf("M-Pesa" to "📱", "Cash on Delivery" to "💵", "Bank Transfer" to "🏦").forEach { (method, icon) ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { payMethod = method },
                        colors = CardDefaults.cardColors(containerColor = if (payMethod == method) GreenBg else MaterialTheme.colorScheme.surface),
                        border = BorderStroke(if (payMethod == method) 1.5.dp else 0.5.dp, if (payMethod == method) PrimaryGreen else MaterialTheme.colorScheme.outline),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(icon, fontSize = 20.sp); Spacer(Modifier.width(10.dp))
                            Text(method, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                            if (payMethod == method) Icon(Icons.Default.CheckCircle, null, tint = PrimaryGreen)
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Button(onClick = { ordered = true }, modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                    shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Default.ShoppingCart, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Place Order · $payMethod", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ── PROFILE ──────────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(currentImageUri: String?, onImageSelected: (String) -> Unit, onLogout: () -> Unit) {
    val auth = remember { FirebaseAuth.getInstance() }
    val user = auth.currentUser

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Box(modifier = Modifier.fillMaxWidth()
            .background(Brush.verticalGradient(listOf(PrimaryGreenDark, PrimaryGreen)))
            .padding(24.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.size(90.dp).clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                    if (currentImageUri != null) {
                        coil.compose.AsyncImage(model = currentImageUri, contentDescription = null,
                            modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    } else {
                        Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(50.dp))
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(user?.email ?: "Mkulima Bora Farmer", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                Text("Kenya · Verified Farmer ✅", color = Color.White.copy(alpha = 0.75f), fontSize = 13.sp)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                    ProfileStat("12", "Listings")
                    ProfileStat("48", "Orders")
                    ProfileStat("4.8★", "Rating")
                }
            }
        }
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(
                Triple(Icons.Default.Edit, "Edit Profile", {}),
                Triple(Icons.Default.Notifications, "Notifications", {}),
                Triple(Icons.Default.History, "Order History", {}),
                Triple(Icons.Default.People, "My Community", {}),
                Triple(Icons.Default.Help, "Help & Support", {}),
                Triple(Icons.Default.Info, "About Mkulima Bora", {})
            ).forEach { (icon, label, action) ->
                Card(modifier = Modifier.fillMaxWidth().clickable(onClick = action),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp)) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(icon, null, tint = PrimaryGreen)
                        Spacer(Modifier.width(14.dp))
                        Text(label, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                        Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Button(onClick = {
                auth.signOut()
                onLogout()
            }, modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RedBg),
                shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Default.Logout, null, tint = RedPrimary)
                Spacer(Modifier.width(8.dp))
                Text("Sign Out", color = RedPrimary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ProfileStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Color.White)
        Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
    }
}

// ── SETTINGS ─────────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(isDark: Boolean, onToggleDark: (Boolean) -> Unit, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Settings", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface))
        }
    ) { pad ->
        Column(modifier = Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Appearance", fontWeight = FontWeight.SemiBold, color = PrimaryGreen)
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (isDark) Icons.Default.DarkMode else Icons.Default.LightMode, null, tint = PrimaryGreen)
                    Spacer(Modifier.width(14.dp))
                    Text("Dark Mode", modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                    Switch(checked = isDark, onCheckedChange = onToggleDark,
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = PrimaryGreen))
                }
            }
            Text("Notifications", fontWeight = FontWeight.SemiBold, color = PrimaryGreen)
            listOf("Price Alerts", "Weather Warnings", "New Comments", "Order Updates").forEach { setting ->
                var checked by remember { mutableStateOf(true) }
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(setting, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                        Switch(checked = checked, onCheckedChange = { checked = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = PrimaryGreen))
                    }
                }
            }
            Text("About", fontWeight = FontWeight.SemiBold, color = PrimaryGreen)
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(12.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Mkulima Bora v1.0.0", fontWeight = FontWeight.Medium)
                    Text("Kenya's Digital Farming Hub", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                    Text("Powered by Gemini AI + Firebase", color = PrimaryGreen, fontSize = 12.sp)
                }
            }
        }
    }
}

// ── PLACEHOLDERS ─────────────────────────────────────────────────────────────
@Composable fun WeatherScreen() = PlaceholderScreen("🌤️", "Weather", "Full weather forecasts coming soon")
@Composable fun CommunityScreen() = PlaceholderScreen("👨‍🌾", "Community", "Connect with farmers across Kenya")
@Composable fun CropManagementScreen(onBack: () -> Unit) = PlaceholderScreen("🌱", "My Crops", "Manage your farm records and crop calendar")
@Composable fun RecordsScreen(onBack: () -> Unit) = PlaceholderScreen("📋", "Farm Records", "Track your expenses, harvests and income")

@Composable
fun PlaceholderScreen(emoji: String, title: String, subtitle: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
            Text(emoji, fontSize = 64.sp)
            Spacer(Modifier.height(16.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            Spacer(Modifier.height(8.dp))
            Text(subtitle, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(24.dp))
            Text("Coming soon", color = PrimaryGreen, fontWeight = FontWeight.SemiBold)
        }
    }
}
