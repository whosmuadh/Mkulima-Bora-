package com.example.mkulimabora.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.mkulimabora.ui.theme.*
import com.google.accompanist.permissions.*
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DiseaseScanScreen(onBack: () -> Unit) {
    val viewModel: PlantScanViewModel = viewModel()
    val scanResult by viewModel.scanResult.collectAsState()
    val isAnalysing by viewModel.isAnalysing.collectAsState()
    val error by viewModel.error.collectAsState()

    val context = LocalContext.current
    var capturedImageFile by remember { mutableStateOf<File?>(null) }
    var showCamera by remember { mutableStateOf(false) }
    var showResult by remember { mutableStateOf(false) }

    val cameraPermission = rememberPermissionState(android.Manifest.permission.CAMERA)
    val galleryPermission = rememberPermissionState(
        if (android.os.Build.VERSION.SDK_INT >= 33)
            android.Manifest.permission.READ_MEDIA_IMAGES
        else
            android.Manifest.permission.READ_EXTERNAL_STORAGE
    )

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            val file = uriToFile(context, it)
            capturedImageFile = file
            showResult = false
            viewModel.reset()
        }
    }

    LaunchedEffect(scanResult) {
        if (scanResult != null) showResult = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Plant Doctor", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Text("AI-powered disease scanner", style = MaterialTheme.typography.labelSmall, color = PrimaryGreenMid)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (showCamera) showCamera = false else onBack()
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {

            if (showCamera && cameraPermission.status.isGranted) {
                CameraView(
                    onImageCaptured = { file ->
                        capturedImageFile = file
                        showCamera = false
                        showResult = false
                        viewModel.reset()
                    },
                    onClose = { showCamera = false }
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Hero gradient banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (capturedImageFile != null) 280.dp else 220.dp)
                            .background(
                                Brush.verticalGradient(listOf(PrimaryGreenDark, PrimaryGreenLight))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (capturedImageFile != null) {
                            AsyncImage(
                                model = capturedImageFile,
                                contentDescription = "Captured plant",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            // Overlay
                            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.25f)))
                            if (isAnalysing) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(48.dp))
                                    Spacer(Modifier.height(12.dp))
                                    Text("Analysing plant…", color = Color.White, fontWeight = FontWeight.SemiBold)
                                    Text("This may take a moment", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                                }
                            }
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                                Text("🌿", fontSize = 56.sp)
                                Spacer(Modifier.height(12.dp))
                                Text("Scan Your Plant", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                                Text(
                                    "Take a photo or upload an image.\nOur AI will diagnose diseases, pests,\nand give you a full treatment plan.",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 20.sp,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    // Action buttons
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Camera button
                        Button(
                            onClick = {
                                if (cameraPermission.status.isGranted) {
                                    showCamera = true
                                } else {
                                    cameraPermission.launchPermissionRequest()
                                }
                            },
                            modifier = Modifier.weight(1f).height(52.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Camera", fontWeight = FontWeight.SemiBold)
                        }

                        // Gallery button
                        OutlinedButton(
                            onClick = {
                                if (galleryPermission.status.isGranted) {
                                    galleryLauncher.launch("image/*")
                                } else {
                                    galleryPermission.launchPermissionRequest()
                                }
                            },
                            modifier = Modifier.weight(1f).height(52.dp),
                            border = BorderStroke(1.5.dp, PrimaryGreen),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(20.dp), tint = PrimaryGreen)
                            Spacer(Modifier.width(8.dp))
                            Text("Gallery", color = PrimaryGreen, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    // Analyse button
                    if (capturedImageFile != null && !isAnalysing && scanResult == null) {
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.analysePlant(capturedImageFile!!) },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(52.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AmberPrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Biotech, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Analyse Plant Now", fontWeight = FontWeight.Bold)
                        }
                    }

                    // Error
                    error?.let {
                        Spacer(Modifier.height(12.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                            colors = CardDefaults.cardColors(containerColor = RedBg)
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = RedPrimary)
                                Spacer(Modifier.width(8.dp))
                                Text(it, color = RedPrimary, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    // Diagnosis result
                    scanResult?.let { result ->
                        Spacer(Modifier.height(16.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(2.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier.size(40.dp).background(GreenBg, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("🔬", fontSize = 20.sp)
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text("Plant Doctor Report", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                        Text("AI-generated diagnosis", style = MaterialTheme.typography.labelSmall, color = PrimaryGreenMid)
                                    }
                                }
                                Divider(modifier = Modifier.padding(vertical = 14.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                                MarkdownText(text = result, color = MaterialTheme.colorScheme.onSurface)
                                Spacer(Modifier.height(14.dp))
                                OutlinedButton(
                                    onClick = {
                                        capturedImageFile = null
                                        viewModel.reset()
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    border = BorderStroke(1.dp, PrimaryGreen)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Scan Another Plant", color = PrimaryGreen)
                                }
                            }
                        }
                        Spacer(Modifier.height(20.dp))
                    }

                    // Tips if no image yet
                    if (capturedImageFile == null) {
                        Spacer(Modifier.height(24.dp))
                        Text("📸 Tips for best results", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        val tips = listOf(
                            "🔍" to "Get close to affected leaves or stems",
                            "☀️" to "Use good lighting — natural daylight is best",
                            "🖼️" to "Include both healthy and diseased parts",
                            "📐" to "Keep the camera steady and image in focus"
                        )
                        tips.forEach { (icon, tip) ->
                            Row(modifier = Modifier.padding(horizontal = 20.dp, vertical = 5.dp), verticalAlignment = Alignment.Top) {
                                Text(icon, fontSize = 16.sp)
                                Spacer(Modifier.width(10.dp))
                                Text(tip, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CameraView(onImageCaptured: (File) -> Unit, onClose: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraExecutor: ExecutorService = remember { Executors.newSingleThreadExecutor() }

    val previewView = remember { PreviewView(context) }
    var imageCapture: ImageCapture? by remember { mutableStateOf(null) }

    DisposableEffect(Unit) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
            val capture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()
            imageCapture = capture
            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, capture)
            } catch (e: Exception) { e.printStackTrace() }
        }, ContextCompat.getMainExecutor(context))

        onDispose { cameraExecutor.shutdown() }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())

        // Overlay frame
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(260.dp)
                    .border(2.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
            )
            Text(
                "Position the plant inside the frame",
                color = Color.White,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 80.dp)
                    .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(8.dp)).padding(horizontal = 12.dp, vertical = 6.dp),
                fontSize = 13.sp
            )
        }

        // Capture button
        Box(modifier = Modifier.fillMaxSize().padding(bottom = 48.dp), contentAlignment = Alignment.BottomCenter) {
            Row(horizontalArrangement = Arrangement.spacedBy(40.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(48.dp).background(Color.White.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }

                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(Color.White, CircleShape)
                        .clickable {
                            val outputFile = createImageFile(context)
                            val outputOptions = ImageCapture.OutputFileOptions.Builder(outputFile).build()
                            imageCapture?.takePicture(
                                outputOptions,
                                cameraExecutor,
                                object : ImageCapture.OnImageSavedCallback {
                                    override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                                        ContextCompat.getMainExecutor(context).execute {
                                            onImageCaptured(outputFile)
                                        }
                                    }
                                    override fun onError(exc: ImageCaptureException) { exc.printStackTrace() }
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(modifier = Modifier.size(60.dp).background(Color.White, CircleShape).border(3.dp, Color.LightGray, CircleShape))
                }

                Box(modifier = Modifier.size(48.dp))
            }
        }
    }
}

fun createImageFile(context: Context): File {
    val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
    val storageDir = context.cacheDir
    return File.createTempFile("PLANT_${timestamp}_", ".jpg", storageDir)
}

fun uriToFile(context: Context, uri: Uri): File {
    val inputStream = context.contentResolver.openInputStream(uri)!!
    val file = createImageFile(context)
    file.outputStream().use { inputStream.copyTo(it) }
    return file
}
