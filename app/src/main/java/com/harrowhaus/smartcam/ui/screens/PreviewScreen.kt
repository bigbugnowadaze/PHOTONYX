package com.harrowhaus.smartcam.ui.screens

import androidx.compose.foundation.clickable

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.core.content.ContextCompat
import com.harrowhaus.smartcam.device.DeviceCapabilityProbe
import com.harrowhaus.smartcam.nativebridge.NativeBridge
import com.harrowhaus.smartcam.policy.CapturePolicy
import com.harrowhaus.smartcam.policy.DeviceCapability
import com.harrowhaus.smartcam.policy.DevicePolicyDecider
import com.harrowhaus.smartcam.burst.BurstPolicies
import com.harrowhaus.smartcam.burst.CameraXBurstManager
import android.net.Uri
import androidx.compose.ui.Alignment
import kotlinx.coroutines.launch
import androidx.camera.core.ImageCapture
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay

@Composable
fun PreviewScreen() {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var imageCaptureUseCase by remember { mutableStateOf<ImageCapture?>(null) }
    var cameraInstance by remember { mutableStateOf<androidx.camera.core.Camera?>(null) }
    
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val report = remember { DeviceCapabilityProbe(context).probe() }
    val backCamera = report.cameras.firstOrNull { it.lensFacing == "back" }
    
    val capability = DeviceCapability(
        rawSupported = backCamera?.rawSupported ?: false,
        gyroSupported = true,
        hardwareLevel = backCamera?.level ?: "unknown",
        maxBurstFrames = if (backCamera?.burstSupported == true) 10 else 3,
        cfaPattern = backCamera?.cfaPattern ?: 0
    )
    var mockScene by remember { mutableStateOf("AUTO") }
    var showDevSettings by remember { mutableStateOf(false) }
    var lastDebugAlignments by remember { mutableStateOf<String?>(null) }

    val sceneMeta = when (mockScene) {
        "DARK" -> com.harrowhaus.smartcam.policy.SceneMetadata(iso = 1600, exposureTimeNs = 50_000_000L, clippingRatio = 0.0f, motionJitter = 0.0f)
        "HDR" -> com.harrowhaus.smartcam.policy.SceneMetadata(iso = 100, exposureTimeNs = 10_000_000L, clippingRatio = 0.1f, motionJitter = 0.0f)
        "SHAKY" -> com.harrowhaus.smartcam.policy.SceneMetadata(iso = 400, exposureTimeNs = 20_000_000L, clippingRatio = 0.0f, motionJitter = 0.5f)
        else -> null
    }
    val decision = com.harrowhaus.smartcam.policy.DevicePolicyDecider.decide(capability, sceneMeta)


    val gyroManager = remember {
        try {
            com.harrowhaus.smartcam.sensor.GyroManager(context)
        } catch (e: Exception) {
            android.util.Log.e("SmartCam", "Failed to init GyroManager", e)
            null
        }
    }
    DisposableEffect(Unit) {
        gyroManager?.start()
        onDispose { gyroManager?.stop() }
    }

    var uiState by remember { mutableStateOf<CameraUiState>(CameraUiState.Ready(decision.capturePolicy.name)) }
    var lastImageUri by remember { mutableStateOf<android.net.Uri?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopControlBar(
                onSettingsClick = { showDevSettings = true }
            )
            
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                if (hasCameraPermission) {
                    CameraPreviewView(
                        capability = capability,
                        decision = decision,
                        onImageCaptureReady = { capture -> imageCaptureUseCase = capture },
                        onCameraReady = { camera -> cameraInstance = camera }
                    )
                    
                    // Processing overlay
                    if (uiState is CameraUiState.Processing) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.5f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (uiState as CameraUiState.Processing).statusMessage,
                                color = androidx.compose.ui.graphics.Color.White,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                        Text("Camera permission required.")
                    }
                }
            }
            
            ModeSelector()
            
            CaptureControlsBar(
                uiState = uiState,
                lastImageUri = lastImageUri,
                onCaptureClick = {
                    if (uiState !is CameraUiState.Ready) return@CaptureControlsBar
                    uiState = CameraUiState.Capturing(0f)
                    imageCaptureUseCase?.let { capture ->
                        coroutineScope.launch {
                            try {
                                val control = cameraInstance?.cameraControl ?: throw IllegalStateException("Camera not ready")
                                val manager = CameraXBurstManager(capture, control, gyroManager, ContextCompat.getMainExecutor(context))
                                val frames = manager.captureBurst(decision.burstPolicy) { current, total ->
                                    uiState = CameraUiState.Capturing(current.toFloat() / total)
                                }
                                
                                android.util.Log.d("SmartCam", "Burst capture complete. Received ${frames.size} frames.")
                                uiState = CameraUiState.Processing("Aligning & Merging...")
                                
                                if (frames.isNotEmpty()) {
                                    val firstFrame = frames.first()
                                    val yStride = firstFrame.metadata["yRowStride"]?.toInt() ?: firstFrame.width
                                    val uStride = firstFrame.metadata["uRowStride"]?.toInt() ?: (firstFrame.width / 2)
                                    val vStride = firstFrame.metadata["vRowStride"]?.toInt() ?: (firstFrame.width / 2)
                                    val uPixelStride = firstFrame.metadata["uPixelStride"]?.toInt() ?: 1
                                    val vPixelStride = firstFrame.metadata["vPixelStride"]?.toInt() ?: 1
                                    
                                    val yPlanes = frames.map { it.planeData[0] }.toTypedArray()
                                    val uPlanes = frames.map { if (it.planeData.size > 1) it.planeData[1] else ByteArray(0) }.toTypedArray()
                                    val vPlanes = frames.map { if (it.planeData.size > 2) it.planeData[2] else ByteArray(0) }.toTypedArray()
                                    
                                    val gyroPitches = frames.map { it.metadata["gyroPitch"]?.toFloat() ?: 0f }.toFloatArray()
                                    val gyroYaws = frames.map { it.metadata["gyroYaw"]?.toFloat() ?: 0f }.toFloatArray()
                                    
                                    val resultNv21 = withContext(Dispatchers.Default) {
                                        NativeBridge.nativeProcessBurst(
                                            decision.burstPolicy.mode.ordinal,
                                            firstFrame.format.ordinal,
                                            capability.cfaPattern,
                                            firstFrame.width,
                                            firstFrame.height,
                                            yStride,
                                            uStride,
                                            vStride,
                                            uPixelStride,
                                            vPixelStride,
                                            yPlanes,
                                            uPlanes,
                                            vPlanes,
                                            gyroPitches,
                                            gyroYaws
                                        )
                                    }
                                    val metadataJson = NativeBridge.nativeGetLastProcessMetadata()
                                    android.util.Log.d("SmartCam", "Native processing complete. Result size: ${resultNv21?.size} bytes. Metadata: $metadataJson")
                                    
                                    withContext(Dispatchers.Main) {
                                        lastDebugAlignments = metadataJson
                                    }
                                    
                                    val rotationDegrees = firstFrame.metadata["rotation"]?.toInt() ?: 0

                                    if (resultNv21 != null) {
                                        withContext(Dispatchers.IO) {
                                            val savedName = ImageUtils.saveResultToJpeg(context, resultNv21, firstFrame.width, firstFrame.height, "merged", rotationDegrees)
                                            // For base, we need to construct NV21 manually if we want color comparison
                                            val baseNv21 = ImageUtils.constructNv21(
                                                firstFrame.planeData[0],
                                                if (firstFrame.planeData.size > 1) firstFrame.planeData[1] else ByteArray(0),
                                                if (firstFrame.planeData.size > 2) firstFrame.planeData[2] else ByteArray(0),
                                                firstFrame.width, firstFrame.height, yStride, uStride, vStride, uPixelStride, vPixelStride
                                            )
                                            val baseName = ImageUtils.saveResultToJpeg(context, baseNv21, firstFrame.width, firstFrame.height, "base", rotationDegrees)
                                            android.util.Log.d("SmartCam", "Saved fused image: $savedName")
                                            if (savedName != null) {
                                                val savedUri = Uri.fromFile(java.io.File(context.getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES), savedName))
                                                withContext(Dispatchers.Main) {
                                                    uiState = CameraUiState.Success("Saved to Gallery!", savedUri)
                                                    lastImageUri = savedUri
                                                    // Reset after 3 seconds
                                                    coroutineScope.launch {
                                                        kotlinx.coroutines.delay(3000)
                                                        uiState = CameraUiState.Ready(decision.capturePolicy.name)
                                                    }
                                                }
                                            } else {
                                                withContext(Dispatchers.Main) {
                                                    uiState = CameraUiState.RecoverableError("Failed to save image.")
                                                    coroutineScope.launch {
                                                        kotlinx.coroutines.delay(3000)
                                                        uiState = CameraUiState.Ready(decision.capturePolicy.name)
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        withContext(Dispatchers.IO) {
                                            val fallbackNv21 = ImageUtils.constructNv21(
                                                firstFrame.planeData[0],
                                                if (firstFrame.planeData.size > 1) firstFrame.planeData[1] else ByteArray(0),
                                                if (firstFrame.planeData.size > 2) firstFrame.planeData[2] else ByteArray(0),
                                                firstFrame.width, firstFrame.height, yStride, uStride, vStride, uPixelStride, vPixelStride
                                            )
                                            val fallbackName = ImageUtils.saveResultToJpeg(context, fallbackNv21, firstFrame.width, firstFrame.height, "fallback", rotationDegrees)
                                            if (fallbackName != null) {
                                                val savedUri = Uri.fromFile(java.io.File(context.getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES), fallbackName))
                                                withContext(Dispatchers.Main) {
                                                    uiState = CameraUiState.RecoverableError("Processing failed. Saved fallback.")
                                                    lastImageUri = savedUri
                                                    coroutineScope.launch {
                                                        kotlinx.coroutines.delay(3000)
                                                        uiState = CameraUiState.Ready(decision.capturePolicy.name)
                                                    }
                                                }
                                            } else {
                                                withContext(Dispatchers.Main) {
                                                    uiState = CameraUiState.RecoverableError("Processing and save failed.")
                                                    coroutineScope.launch {
                                                        kotlinx.coroutines.delay(3000)
                                                        uiState = CameraUiState.Ready(decision.capturePolicy.name)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    withContext(Dispatchers.Main) {
                                        uiState = CameraUiState.RecoverableError("No frames captured.")
                                        coroutineScope.launch {
                                            kotlinx.coroutines.delay(3000)
                                            uiState = CameraUiState.Ready(decision.capturePolicy.name)
                                        }
                                    }
                                }
                            } catch (e: Exception) {
                                android.util.Log.e("SmartCam", "Capture failed", e)
                                uiState = CameraUiState.RecoverableError("Error: ${e.message}")
                                coroutineScope.launch {
                                    kotlinx.coroutines.delay(3000)
                                    uiState = CameraUiState.Ready(decision.capturePolicy.name)
                                }
                            }
                        }
                    }
                }
            )
        }
        
        if (showDevSettings) {
            androidx.compose.ui.window.Dialog(onDismissRequest = { showDevSettings = false }) {
                DebugSettingsPanel(
                    report = report,
                    capability = capability,
                    decision = decision,
                    mockScene = mockScene,
                    onMockSceneChange = { mockScene = it },
                    lastDebugAlignments = lastDebugAlignments,
                    onClose = { showDevSettings = false }
                )
            }
        }
    }
}

@Composable
fun CameraPreviewView(
    capability: com.harrowhaus.smartcam.policy.DeviceCapability,
    decision: com.harrowhaus.smartcam.policy.PolicyDecision,
    onImageCaptureReady: (ImageCapture) -> Unit, 
    onCameraReady: (androidx.camera.core.Camera) -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val executor = ContextCompat.getMainExecutor(ctx)
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                
                val targetFormat = if (capability.rawSupported && decision.capturePolicy == com.harrowhaus.smartcam.policy.CapturePolicy.RAW_BURST) {
                    android.graphics.ImageFormat.RAW_SENSOR
                } else {
                    android.graphics.ImageFormat.YUV_420_888
                }

                val imageCapture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .setBufferFormat(targetFormat)
                    .build()
                
                onImageCaptureReady(imageCapture)

                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                try {
                    cameraProvider.unbindAll()
                    val camera = cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        imageCapture
                    )
                    onCameraReady(camera)
                } catch (exc: Exception) {
                    exc.printStackTrace()
                }
            }, executor)
            previewView
        },
        modifier = Modifier.fillMaxSize()
    )
}
