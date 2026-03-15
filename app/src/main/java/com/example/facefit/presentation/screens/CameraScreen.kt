package com.example.facefit.presentation.screens

import android.Manifest
import com.example.facefit.presentation.components.FaceFilterOverlay
import com.example.facefit.presentation.components.FilterCarousel
import com.example.facefit.utils.FaceDetectionAnalyzer
import com.example.facefit.viewmodels.CameraViewModel
import android.util.Size
import android.view.ViewGroup
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.Executors

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraScreen(
    onSignOut: () -> Unit,
    viewModel: CameraViewModel
) {
    val cameraPermission = rememberPermissionState(Manifest.permission.CAMERA)

    LaunchedEffect(Unit) {
        if (!cameraPermission.status.isGranted) {
            cameraPermission.launchPermissionRequest()
        }
    }

    if (cameraPermission.status.isGranted) {
        CameraContent(viewModel = viewModel, onSignOut = onSignOut)
    } else {
        CameraPermissionRationale(onRequest = { cameraPermission.launchPermissionRequest() })
    }
}

@Composable
private fun CameraContent(
    viewModel: CameraViewModel,
    onSignOut: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    // Capture flash animation
    var showFlash by remember { mutableStateOf(false) }
    val flashAlpha by animateFloatAsState(
        targetValue = if (showFlash) 1f else 0f,
        animationSpec = tween(150),
        label = "flash"
    )

    // Success toast
    LaunchedEffect(uiState.captureSuccess) {
        if (uiState.captureSuccess) {
            delay(2000)
           viewModel.clearCaptureSuccess()
        }
    }

    // CameraX refs
    var previewView by remember { mutableStateOf<PreviewView?>(null) }
    var captureCallback by remember { mutableStateOf<(() -> Unit)?>(null) }

    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {

        // ── Camera Preview ────────────────────────────────────────────────────
        AndroidView(
            factory = { ctx ->
                PreviewView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                    previewView = this
                }
            },
            modifier = Modifier.fillMaxSize(),
            update = { pv ->
                val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(pv.surfaceProvider)
                    }

                    val analyzer = FaceDetectionAnalyzer { faces, w, h ->
                        viewModel.onFacesDetected(faces, w, h)
                    }
                    val imageAnalysis = ImageAnalysis.Builder()
                        .setTargetResolution(Size(640, 480))
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                        .also { it.setAnalyzer(cameraExecutor, analyzer) }

                    val cameraSelector = if (uiState.isFrontCamera)
                        CameraSelector.DEFAULT_FRONT_CAMERA
                    else
                        CameraSelector.DEFAULT_BACK_CAMERA

                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview, imageAnalysis)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }, ContextCompat.getMainExecutor(context))
            }
        )

        // ── Filter Overlay ───────────────────────────────────────────────────
        if (uiState.imageWidth > 0 && uiState.imageHeight > 0) {
            FaceFilterOverlay(
                faces = uiState.detectedFaces,
                filter = uiState.selectedFilter,
                imageWidth = uiState.imageWidth,
                imageHeight = uiState.imageHeight,
                isFrontCamera = uiState.isFrontCamera,
                modifier = Modifier.fillMaxSize()
            )
        }

        // ── Capture Flash ────────────────────────────────────────────────────
        if (showFlash) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = flashAlpha))
            )
        }

        // ── Top Bar ───────────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Face detection indicator
            AnimatedVisibility(
                visible = uiState.detectedFaces.isNotEmpty(),
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut()
            ) {
                Surface(
                    color = Color(0xFF1B5E20).copy(alpha = 0.8f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Row(
                        Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(8.dp).clip(CircleShape)
                                .background(Color(0xFF69F0AE))
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "${uiState.detectedFaces.size} face${if (uiState.detectedFaces.size > 1) "s" else ""} detected",
                            color = Color.White, fontSize = 12.sp
                        )
                    }
                }
            }

            IconButton(
                onClick = onSignOut,
                modifier = Modifier
                    .background(Color.Black.copy(0.5f), CircleShape)
                    .size(40.dp)
            ) {
               Icon(Icons.Default.AccountBox, contentDescription = "Sign out", tint = Color.White)
            }
        }

        // ── Bottom Controls ───────────────────────────────────────────────────
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
        ) {
            FilterCarousel(
                filters = viewModel.filters,
                selectedFilter = uiState.selectedFilter,
                onFilterSelected = viewModel::selectFilter
            )

            Spacer(Modifier.height(12.dp))

            // Shutter row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 40.dp)
                    .padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Flip camera
                IconButton(
                    onClick = viewModel::toggleCamera,
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.White.copy(0.15f), CircleShape)
                ) {
                    Icon(Icons.Default.Menu, "Flip camera", tint = Color.White)
                }

                // Capture
                CaptureButton(
                    onClick = {
                        scope.launch {
                            showFlash = true
                            delay(300)
                            showFlash = false
                            previewView?.bitmap?.let { bmp ->
                                viewModel.capturePhoto(context, bmp)
                            }
                        }
                    },
                    isProcessing = uiState.isProcessingCapture
                )

                // Filter count indicator
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.White.copy(0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = uiState.selectedFilter.emoji,
                        fontSize = 22.sp
                    )
                }
            }
        }

        // ── Success Toast ─────────────────────────────────────────────────────
        AnimatedVisibility(
            visible = uiState.captureSuccess,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 60.dp)
        ) {
            Surface(
                color = Color(0xFF1B5E20).copy(0.9f),
                shape = RoundedCornerShape(24.dp)
            ) {
                Row(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF69F0AE))
                    Spacer(Modifier.width(8.dp))
                    Text("Saved to gallery!", color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun CaptureButton(onClick: () -> Unit, isProcessing: Boolean) {
    val scale by animateFloatAsState(
        targetValue = if (isProcessing) 0.9f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "capture_scale"
    )

    Box(
        modifier = Modifier
            .size(76.dp)
            .scale(scale),
        contentAlignment = Alignment.Center
    ) {
        // Outer ring
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(CircleShape)
                .background(Color.White.copy(0.3f))
        )
        // Inner button
        IconButton(
            onClick = onClick,
            enabled = !isProcessing,
            modifier = Modifier
                .size(62.dp)
                .background(Color.White, CircleShape)
        ) {
            if (isProcessing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.Black,
                    strokeWidth = 3.dp
                )
            } else {
                Icon(Icons.Default.Face, "Capture", tint = Color.Black, modifier = Modifier.size(28.dp))
            }
        }
    }
}

@Composable
private fun CameraPermissionRationale(onRequest: () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
            Text("📷", fontSize = 64.sp)
            Spacer(Modifier.height(16.dp))
            Text("Camera Permission Required", color = Color.White, fontSize = 20.sp)
            Spacer(Modifier.height(8.dp))
            Text("FaceFit AR needs camera access to apply face filters.", color = Color.Gray, fontSize = 14.sp)
            Spacer(Modifier.height(24.dp))
            Button(onClick = onRequest) { Text("Grant Permission") }
        }
    }
}
