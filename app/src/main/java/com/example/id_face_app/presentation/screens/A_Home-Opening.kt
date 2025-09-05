package com.example.id_face_app.presentation.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.graphics.Matrix
import android.graphics.Rect
import android.graphics.YuvImage
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.id_face_app.presentation.viewmodels.HomeViewModel
import kotlinx.coroutines.delay
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

// DATA CLASS
data class WorkingTime(
    val hours: Int,
    val minutes: Int,
    val seconds: Int,
    val totalMinutes: Int
)

// MAIN COMPOSABLE ENTRY POINT
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckInApp(
    viewModel: HomeViewModel = hiltViewModel(),
    navController: NavController
) {
    val context = LocalContext.current
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.onCameraPermissionGranted()
        } else {
            viewModel.closeCamera()
        }
    }

    LaunchedEffect(viewModel.showCamera.value) {
        if (viewModel.showCamera.value) {
            val permissionState = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
            if (permissionState != PackageManager.PERMISSION_GRANTED) {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            } else {
                viewModel.onCameraPermissionGranted()
            }
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            viewModel.updateCurrentTime()
            delay(1000)
        }
    }

    val showCamera by viewModel.showCamera

    if (showCamera) {
        CameraScreen(
            viewModel = viewModel,
            onClose = { viewModel.closeCamera() }
        )
    } else {
        MainScreen(viewModel = viewModel, navController = navController)
    }
}

// UI SCREENS
@Composable
fun CameraScreen(
    viewModel: HomeViewModel,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isProcessing by viewModel.isProcessing
    val showSuccessAnimation by viewModel.showSuccessAnimation
    val showFailureAnimation by viewModel.showFailureAnimation
    val isCheckingOut by viewModel.isCheckingOut
    val waitingForPermission by viewModel.waitingForPermission
    val cameraPermissionGranted by viewModel.cameraPermissionGranted
    val triggerCapture by viewModel.triggerCapture
    val homeViewModel: HomeViewModel = hiltViewModel()

    var imageCapture: ImageCapture? by remember { mutableStateOf(null) }
    val cameraExecutor: ExecutorService = remember { Executors.newSingleThreadExecutor() }

    // Tự động ẩn animation thành công sau 1,5 giây và tiếp tục
    LaunchedEffect(showSuccessAnimation) {
        if (showSuccessAnimation) {
            delay(1500) // Hiển thị animation thành công 2,5 giây
            viewModel.resetAnimationsAndContinue()
        }
    }

    // Tự động ẩn animation thất bại sau 1,5 giây và thử lại
    LaunchedEffect(showFailureAnimation) {
        if (showFailureAnimation) {
            delay(1500) // Hiển thị animation thất bại 1,5 giây
            viewModel.resetAnimationsAndRetry()
        }
    }

    // Tự động chụp ảnh sau 5 giây khi triggerCapture là true
    LaunchedEffect(triggerCapture) {
        if (triggerCapture) {
            delay(5000) // Chờ 5 giây trước khi chụp
            imageCapture?.let { capture ->
                captureImageAndProcess(
                    imageCapture = capture,
                    executor = cameraExecutor,
                    onImageCaptured = { bytes ->
                        viewModel.processCapturedImage(bytes)
                    },
                    onError = {
                        Log.e("CameraScreen", "Image capture failed", it)
                        viewModel.showFailureAndRetry()
                    }
                )
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Camera Preview
        if (cameraPermissionGranted) {
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build()
                        imageCapture = ImageCapture.Builder().build()
                        val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA

                        preview.setSurfaceProvider(previewView.surfaceProvider)

                        try {
                            cameraProvider.unbindAll()
                            if(cameraProvider.hasCamera(cameraSelector)) {
                                cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    cameraSelector,
                                    preview,
                                    imageCapture
                                )
                            } else {
                                Log.e("CameraScreen", "Front camera is not available.")
                                onClose()
                            }
                        } catch (exc: Exception) {
                            Log.e("CameraScreen", "Use case binding failed", exc)
                        }
                    }, ContextCompat.getMainExecutor(ctx))

                    previewView
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Lớp phủ UI
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Gray.copy(alpha = 0.4f)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Text(
                    text = if (isCheckingOut) "Check-Out Verification" else "Check-In Verification",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.width(48.dp))
            }

            Spacer(modifier = Modifier.weight(1f))

            // Khung nhận diện khuôn mặt và animations
            Box(
                modifier = Modifier.size(250.dp),
                contentAlignment = Alignment.Center
            ) {
                // Vòng tròn nhận diện
                Canvas(modifier = Modifier.size(250.dp)) {
                    val strokeColor = when {
                        showSuccessAnimation -> Color.Green
                        showFailureAnimation -> Color.Red
                        isProcessing -> Color.Yellow
                        triggerCapture -> Color.White
                        waitingForPermission -> Color.Gray
                        else -> Color.White
                    }

                    drawCircle(
                        color = strokeColor,
                        radius = 125.dp.toPx(),
                        style = Stroke(width = 4.dp.toPx())
                    )
                }

                when {
                    showSuccessAnimation -> SuccessCheckmark()
                    showFailureAnimation -> FailureX()
                    isProcessing -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(50.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "Đang xử lý...", color = Color.White, fontSize = 14.sp)
                        }
                    }
                    waitingForPermission -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Camera",
                                tint = Color.White,
                                modifier = Modifier.size(50.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "Đang chờ quyền camera...", color = Color.White, fontSize = 14.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Hướng dẫn
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 32.dp)
            ) {
                val instructionText = when {
                    showSuccessAnimation -> if (isCheckingOut) "Check-out thành công!" else "Check-in thành công!"
                    showFailureAnimation -> "Nhận diện thất bại! Đang thử lại..."
                    isProcessing -> "Đang xác thực danh tính..."
                    waitingForPermission -> "Vui lòng cấp quyền sử dụng camera"
                    triggerCapture -> "Hãy giữ khuôn mặt trong khung hình"
                    else -> "Định vị khuôn mặt trong khung tròn"
                }

                Text(
                    text = instructionText,
                    color = Color.White,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Medium
                )

                if (!waitingForPermission && !showSuccessAnimation && !showFailureAnimation) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "• Giữ khuôn mặt thẳng và nhìn vào camera\n• Đảm bảo ánh sáng đầy đủ\n• Không di chuyển trong quá trình chụp",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(112.dp))
        }
    }
}


@Composable
fun MainScreen(viewModel: HomeViewModel, navController: NavController) {
    val checkInTime by viewModel.checkInTime
    val checkOutTime by viewModel.checkOutTime
    val hasCheckedIn by viewModel.hasCheckedIn
    val hasCheckedOut by viewModel.hasCheckedOut
    val workingTime = viewModel.getWorkingTime()
    val userProfile by viewModel.userProfile

    val standardWorkMinutes = 480 // 8 hours
    val progressPercentage = (workingTime.totalMinutes.toFloat() / standardWorkMinutes * 100f).coerceAtMost(100f)
    var selectedIndex by remember { mutableStateOf(-1) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE0E0E0))
                    .clickable { navController.navigate("account") },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(35.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = "Good Morning,", fontSize = 16.sp, color = Color.Gray)
                Text(
                    text = userProfile?.fullName ?: "Đang tải...",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = userProfile?.role ?: "...",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = { navController.navigate("login") }) {
                Icon(
                    imageVector = Icons.Default.Start,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(670.dp)
                .padding(horizontal = 8.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE0E0E0)),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(
                    progress = progressPercentage,
                    workingTime = workingTime,
                    modifier = Modifier.padding(vertical = 16.dp),
                    viewModel = viewModel
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(start = 40.dp)) {
                        Text(
                            text = if (hasCheckedIn && checkInTime != null) SimpleDateFormat("HH:mm", Locale.getDefault()).format(checkInTime!!) else "--:--",
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Text(
                            text = if (hasCheckedIn) "Online" else "--",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Gray
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(end = 40.dp)) {
                        Text(
                            text = if (hasCheckedOut && checkOutTime != null) SimpleDateFormat("HH:mm", Locale.getDefault()).format(checkOutTime!!) else "--:--",
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Text(
                            text = if (hasCheckedOut) "Offline" else "--",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = { if (!hasCheckedIn) viewModel.startCheckIn() },
                        modifier = Modifier.weight(1f).height(45.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (hasCheckedIn) Color(0xFF808080) else Color(0xFF000000)),
                        enabled = !hasCheckedIn
                    ) {
                        Text(text = "Check-In", fontSize = 18.sp, color = Color.White, fontWeight = FontWeight.Medium)
                    }
                    Spacer(modifier = Modifier.width(40.dp))
                    Button(
                        onClick = { if (hasCheckedIn && !hasCheckedOut) viewModel.startCheckOut() },
                        modifier = Modifier.weight(1f).height(45.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (hasCheckedOut || !hasCheckedIn) Color(0xFF808080) else Color(0xFF000000)),
                        enabled = hasCheckedIn && !hasCheckedOut
                    ) {
                        Text(text = "Check-Out", fontSize = 18.sp, color = Color.White, fontWeight = FontWeight.Medium)
                    }
                }

                Spacer(modifier = Modifier.height(34.dp))

                Column(modifier = Modifier.fillMaxWidth()) {
                    MenuOption(
                        icon = Icons.Default.History,
                        title = "Presence History",
                        isSelected = selectedIndex == 0,
                        onClick = { selectedIndex = 0; navController.navigate("History") }
                    )
                    MenuOption(
                        icon = Icons.Default.AreaChart,
                        title = "Average Working Hours",
                        isSelected = selectedIndex == 1,
                        onClick = { selectedIndex = 1; navController.navigate("AverageWorkingHours") }
                    )
                    MenuOption(
                        icon = Icons.Default.Schedule,
                        title = "Late",
                        isSelected = selectedIndex == 2,
                        onClick = { selectedIndex = 2; navController.navigate("LateWorkingHours") }
                    )
                }
            }
        }
    }
}

// HELPER COMPOSABLES & FUNCTIONS
fun captureImageAndProcess(
    imageCapture: ImageCapture,
    executor: ExecutorService,
    onImageCaptured: (ByteArray) -> Unit,
    onError: (ImageCaptureException) -> Unit
) {
    // Sử dụng cách đơn giản nhất - OutputFileOptions
    val outputStream = ByteArrayOutputStream()
    val outputFileOptions = ImageCapture.OutputFileOptions.Builder(outputStream).build()

    imageCapture.takePicture(
        outputFileOptions,
        executor,
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                try {
                    val imageBytes = outputStream.toByteArray()
                    Log.d("ImageCapture", "Image captured - size: ${imageBytes.size} bytes")
                    onImageCaptured(imageBytes)
                } catch (e: Exception) {
                    Log.e("ImageCapture", "Error processing image: ${e.message}", e)
                    onError(
                        ImageCaptureException(
                            ImageCapture.ERROR_UNKNOWN,
                            "Chuyển đổi ảnh thất bại: ${e.message}",
                            e
                        )
                    )
                }
            }
            override fun onError(exception: ImageCaptureException) {
                Log.e("CameraCapture", "Photo capture failed: ${exception.message}", exception)
                onError(exception)
            }
        }
    )
}

@Composable
fun SuccessCheckmark() {
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "success_scale"
    )
    Box(
        modifier = Modifier.size(120.dp).scale(scale).background(Color.Green, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = Icons.Default.Check, contentDescription = "Success", tint = Color.White, modifier = Modifier.size(60.dp))
    }
}

@Composable
fun FailureX() {
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "failure_scale"
    )
    Box(
        modifier = Modifier.size(120.dp).scale(scale).background(Color.Red, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = Icons.Default.Close, contentDescription = "Failure", tint = Color.White, modifier = Modifier.size(60.dp))
    }
}

@Composable
fun MenuOption(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .padding(vertical = 8.dp)
            .background(color = Color(0xFFBDBDBD), shape = RoundedCornerShape(3.dp))
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isSelected) {
            Box(modifier = Modifier.width(2.dp).fillMaxHeight().background(Color.Black))
        } else {
            Spacer(modifier = Modifier.width(2.dp))
        }
        Spacer(modifier = Modifier.width(2.dp))
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(35.dp).padding(start = 10.dp), tint = Color(0xFF000000))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = title, fontSize = 18.sp, color = Color(0xFF000000), fontWeight = FontWeight.Medium)
    }
}

@Composable
fun CircularProgressIndicator(
    progress: Float,
    workingTime: WorkingTime,
    modifier: Modifier = Modifier,
    size: Int = 240,
    strokeWidth: Float = 7f,
    strokeWidthForeground: Float = 28f,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress / 100f,
        animationSpec = tween(durationMillis = 1000, easing = EaseInOutCubic),
        label = "progress"
    )
    val hasCheckedIn by viewModel.hasCheckedIn
    val currentTime by viewModel.currentTime

    Box(
        modifier = modifier.size(size.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = this.center
            val radius = size.dp.toPx() / 2 - strokeWidth / 2
            drawCircle(color = Color(0xFFAFB1B6), radius = radius, center = center, style = Stroke(width = strokeWidth))
            val sweepAngle = animatedProgress * 360f
            val progressColor = Color(0xFF000000)
            drawArc(color = progressColor, startAngle = -90f, sweepAngle = sweepAngle, useCenter = false, style = Stroke(width = strokeWidthForeground, cap = StrokeCap.Round))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if(hasCheckedIn) "Working hours" else "Time shows",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF000000),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(15.dp))
            Text(
                text = if (hasCheckedIn) String.format("%02d : %02d", workingTime.hours, workingTime.minutes) else SimpleDateFormat("HH:mm", Locale.getDefault()).format(currentTime),
                fontSize = 52.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${String.format("%.0f", progress)}%",
                fontSize = 14.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun CheckInTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF424242),
            primaryContainer = Color(0xFFF5F5F5),
            secondary = Color(0xFF757575),
            background = Color(0xFFF5F5F5),
            surface = Color.White,
            onPrimary = Color.White,
            onSecondary = Color.White,
            onBackground = Color.Black,
            onSurface = Color.Black,
        ),
        content = content
    )
}


/**
 * Chuyển ImageProxy sang ByteArray với xử lý hướng ảnh đúng cách
 * Theo cách làm của các đồ án khác
 */
private fun imageProxyToByteArray(image: ImageProxy, isFrontCamera: Boolean): ByteArray? {
    return try {
        if (image.format != ImageFormat.YUV_420_888) {
            Log.e("ImageConverter", "Unsupported image format: ${image.format}")
            return null
        }

        val yBuffer = image.planes[0].buffer
        val uBuffer = image.planes[1].buffer
        val vBuffer = image.planes[2].buffer

        val ySize = yBuffer.remaining()
        val uSize = uBuffer.remaining()
        val vSize = vBuffer.remaining()

        val nv21 = ByteArray(ySize + uSize + vSize)

        yBuffer.get(nv21, 0, ySize)
        vBuffer.get(nv21, ySize, vSize)
        uBuffer.get(nv21, ySize + vSize, uSize)

        val yuvImage = YuvImage(nv21, ImageFormat.NV21, image.width, image.height, null)
        val out = ByteArrayOutputStream()
        yuvImage.compressToJpeg(Rect(0, 0, yuvImage.width, yuvImage.height), 100, out)
        val imageBytes = out.toByteArray()
        val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)

        val matrix = Matrix().apply {
            // Xoay ảnh theo hướng đúng
            postRotate(image.imageInfo.rotationDegrees.toFloat())
            if (isFrontCamera) {
                // Lật ảnh ngang cho camera trước (giống gương)
                postScale(-1f, 1f, bitmap.width / 2f, bitmap.height / 2f)
            }
        }
        val rotatedBitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)

        val outputStream = ByteArrayOutputStream()
        // Sử dụng chất lượng cao để đảm bảo face recognition
        rotatedBitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
        val compressedBytes = outputStream.toByteArray()
        
        Log.d("ImageConverter", "Image processed - size: ${compressedBytes.size} bytes")
        compressedBytes
    } catch (e: Exception) {
        Log.e("ImageConverter", "Lỗi convert ảnh: ${e.message}", e)
        null
    }
}
/*
package com.example.id_face_app.presentation.screens

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.id_face_app.presentation.viewmodels.HomeViewModel
import kotlinx.coroutines.delay
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

// DATA CLASS
data class WorkingTime(
    val hours: Int,
    val minutes: Int,
    val seconds: Int,
    val totalMinutes: Int
)

// MAIN COMPOSABLE ENTRY POINT
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckInApp(
    viewModel: HomeViewModel = hiltViewModel(),
    navController: NavController
) {
    val context = LocalContext.current
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.onCameraPermissionGranted()
        } else {
            viewModel.closeCamera()
        }
    }

    LaunchedEffect(viewModel.showCamera.value) {
        if (viewModel.showCamera.value) {
            val permissionState = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
            if (permissionState != PackageManager.PERMISSION_GRANTED) {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            } else {
                viewModel.onCameraPermissionGranted()
            }
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            viewModel.updateCurrentTime()
            delay(1000)
        }
    }

    val showCamera by viewModel.showCamera

    if (showCamera) {
        CameraScreen(
            viewModel = viewModel,
            onClose = { viewModel.closeCamera() }
        )
    } else {
        MainScreen(viewModel = viewModel, navController = navController)
    }
}

// UI SCREENS
*/
/*@Composable
fun CameraScreen(
    viewModel: HomeViewModel,
    onClose: () -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val isProcessing by viewModel.isProcessing
    val showSuccessAnimation by viewModel.showSuccessAnimation
    val showFailureAnimation by viewModel.showFailureAnimation
    val isCheckingOut by viewModel.isCheckingOut
    val waitingForPermission by viewModel.waitingForPermission
    val cameraPermissionGranted by viewModel.cameraPermissionGranted
    val triggerCapture by viewModel.triggerCapture

    val imageCapture: ImageCapture = remember { ImageCapture.Builder().build() }
    val cameraExecutor: ExecutorService = remember { Executors.newSingleThreadExecutor() }

    LaunchedEffect(triggerCapture) {
        if (triggerCapture) {
            delay(5000) // Chờ 5 giây trước khi chụp
            captureImageAndProcess(
                imageCapture = imageCapture,
                executor = cameraExecutor,
                onImageCaptured = { bytes ->
                    viewModel.processCapturedImage(bytes)
                },
                onError = {
                    Log.e("CameraScreen", "Image capture failed", it)
                    viewModel.closeCamera()
                }
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (cameraPermissionGranted) {
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build()
                        val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
                        preview.setSurfaceProvider(previewView.surfaceProvider)
                        try {
                            cameraProvider.unbindAll()
                            if(cameraProvider.hasCamera(cameraSelector)) {
                                cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    cameraSelector,
                                    preview,
                                    imageCapture
                                )
                            } else {
                                Log.e("CameraScreen", "Front camera is not available.")
                                onClose()
                            }
                        } catch (exc: Exception) {
                            Log.e("CameraScreen", "Use case binding failed", exc)
                        }
                    }, ContextCompat.getMainExecutor(ctx))
                    previewView
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.4f)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Text(
                    text = if (isCheckingOut) "Check-Out Verification" else "Check-In Verification",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(48.dp))
            }

            Spacer(modifier = Modifier.weight(1f))

            Box(
                modifier = Modifier.size(250.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(250.dp)) {
                    val strokeColor = when {
                        showSuccessAnimation -> Color.Green
                        showFailureAnimation -> Color.Red
                        isProcessing -> Color.Yellow
                        else -> Color.White
                    }
                    drawCircle(
                        color = strokeColor,
                        radius = 125.dp.toPx(),
                        style = Stroke(width = 4.dp.toPx())
                    )
                }

                when {
                    showSuccessAnimation -> SuccessCheckmark()
                    showFailureAnimation -> FailureX()
                    isProcessing -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(50.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "Đang xử lý...", color = Color.White, fontSize = 14.sp)
                        }
                    }
                    waitingForPermission -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Camera",
                                tint = Color.White,
                                modifier = Modifier.size(50.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "Đang chờ quyền camera...", color = Color.White, fontSize = 14.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 32.dp)
            ) {
                val instructionText = when {
                    showSuccessAnimation -> if (isCheckingOut) "Check-out thành công!" else "Check-in thành công!"
                    showFailureAnimation -> "Nhận diện thất bại!"
                    isProcessing -> "Đang xác thực danh tính..."
                    waitingForPermission -> "Vui lòng cấp quyền sử dụng camera"
                    else -> "Hãy giữ khuôn mặt trong khung hình"
                }
                Text(
                    text = instructionText,
                    color = Color.White,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Medium
                )

                if (showFailureAnimation) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { viewModel.resetForRetry() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                    ) {
                        Text("Thử lại", color = Color.Black)
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(112.dp))
        }
    }
}
*//*


@Composable
fun CameraScreen(
    viewModel: HomeViewModel,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isProcessing by viewModel.isProcessing
    val showSuccessAnimation by viewModel.showSuccessAnimation
    val showFailureAnimation by viewModel.showFailureAnimation
    val isCheckingOut by viewModel.isCheckingOut
    val waitingForPermission by viewModel.waitingForPermission
    val cameraPermissionGranted by viewModel.cameraPermissionGranted
    val triggerCapture by viewModel.triggerCapture

    var imageCapture: ImageCapture? by remember { mutableStateOf(null) }
    val cameraExecutor: ExecutorService = remember { Executors.newSingleThreadExecutor() }

    // Tự động ẩn animation sau 2 giây và tiếp tục xác thực
    LaunchedEffect(showSuccessAnimation) {
        if (showSuccessAnimation) {
            delay(2000) // Hiển thị animation thành công 2 giây
            viewModel.resetAnimationsAndContinue() // Reset và tiếp tục hoặc đóng camera tùy logic
        }
    }

    LaunchedEffect(showFailureAnimation) {
        if (showFailureAnimation) {
            delay(2000) // Hiển thị animation thất bại 2 giây
            viewModel.resetAnimationsAndRetry() // Reset animation và thử lại
        }
    }

    LaunchedEffect(triggerCapture) {
        if (triggerCapture) {
            delay(5000) // Chờ 5 giây trước khi chụp
            imageCapture?.let { capture ->
                captureImageAndProcess(
                    imageCapture = capture,
                    executor = cameraExecutor,
                    onImageCaptured = { bytes ->
                        viewModel.processCapturedImage(bytes)
                    },
                    onError = {
                        Log.e("CameraScreen", "Image capture failed", it)
                        // Không đóng camera, thay vào đó hiển thị failure và thử lại
                        viewModel.showFailureAndRetry()
                    }
                )
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Camera Preview - chỉ hiển thị khi đã có quyền
        if (cameraPermissionGranted) {
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build()
                        imageCapture = ImageCapture.Builder().build()
                        val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA

                        preview.setSurfaceProvider(previewView.surfaceProvider)

                        try {
                            cameraProvider.unbindAll()
                            if(cameraProvider.hasCamera(cameraSelector)) {
                                cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    cameraSelector,
                                    preview,
                                    imageCapture
                                )
                            } else {
                                Log.e("CameraScreen", "Front camera is not available.")
                                onClose()
                            }
                        } catch (exc: Exception) {
                            Log.e("CameraScreen", "Use case binding failed", exc)
                        }
                    }, ContextCompat.getMainExecutor(ctx))

                    previewView
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Overlay UI
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.4f)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Text(
                    text = if (isCheckingOut) "Check-Out Verification" else "Check-In Verification",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.width(48.dp))
            }

            Spacer(modifier = Modifier.weight(1f))

            // Face detection frame with animations
            Box(
                modifier = Modifier.size(250.dp),
                contentAlignment = Alignment.Center
            ) {
                // Face detection circle
                Canvas(modifier = Modifier.size(250.dp)) {
                    val strokeColor = when {
                        showSuccessAnimation -> Color.Green
                        showFailureAnimation -> Color.Red
                        isProcessing -> Color.Yellow
                        triggerCapture -> Color.White
                        waitingForPermission -> Color.Gray
                        else -> Color.White
                    }

                    drawCircle(
                        color = strokeColor,
                        radius = 125.dp.toPx(),
                        style = Stroke(width = 4.dp.toPx())
                    )
                }

                when {
                    showSuccessAnimation -> {
                        SuccessCheckmark()
                    }
                    showFailureAnimation -> {
                        FailureX()
                    }
                    isProcessing -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(50.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Đang xử lý...",
                                color = Color.White,
                                fontSize = 14.sp
                            )
                        }
                    }
                    waitingForPermission -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Camera",
                                tint = Color.White,
                                modifier = Modifier.size(50.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Đang chờ quyền camera...",
                                color = Color.White,
                                fontSize = 14.sp
                            )
                        }
                    }
                    // Khi không có animation nào, không hiển thị gì (camera preview thuần)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Instructions
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 32.dp)
            ) {
                val instructionText = when {
                    showSuccessAnimation -> if (isCheckingOut) "Check-out thành công!" else "Check-in thành công!"
                    showFailureAnimation -> "Nhận diện thất bại! Đang thử lại..."
                    isProcessing -> "Đang xác thực danh tính..."
                    waitingForPermission -> "Vui lòng cấp quyền sử dụng camera"
                    triggerCapture -> "Hãy giữ khuôn mặt trong khung hình"
                    else -> "Định vị khuôn mặt trong khung tròn"
                }

                Text(
                    text = instructionText,
                    color = Color.White,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Medium
                )

                if (!waitingForPermission && !showSuccessAnimation && !showFailureAnimation) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "• Giữ khuôn mặt thẳng và nhìn vào camera\n• Đảm bảo ánh sáng đầy đủ\n• Không di chuyển trong quá trình chụp",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(112.dp))
        }
    }
}

@Composable
fun MainScreen(viewModel: HomeViewModel, navController: NavController) {
    val checkInTime by viewModel.checkInTime
    val checkOutTime by viewModel.checkOutTime
    val hasCheckedIn by viewModel.hasCheckedIn
    val hasCheckedOut by viewModel.hasCheckedOut
    val workingTime = viewModel.getWorkingTime()
    val userProfile by viewModel.userProfile

    val standardWorkMinutes = 480
    val progressPercentage = (workingTime.totalMinutes.toFloat() / standardWorkMinutes * 100f).coerceAtMost(100f)
    var selectedIndex by remember { mutableStateOf(-1) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE0E0E0))
                    .clickable { navController.navigate("account") },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(35.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = "Good Morning,", fontSize = 16.sp, color = Color.Gray)
                Text(
                    text = userProfile?.fullName ?: "Đang tải...",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = userProfile?.role ?: "...",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = { navController.navigate("login") }) {
                Icon(
                    imageVector = Icons.Default.Start,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(670.dp)
                .padding(horizontal = 8.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE0E0E0)),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(
                    progress = progressPercentage,
                    workingTime = workingTime,
                    modifier = Modifier.padding(vertical = 16.dp),
                    viewModel = viewModel
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(start = 40.dp)) {
                        Text(
                            text = if (hasCheckedIn && checkInTime != null) SimpleDateFormat("HH:mm", Locale.getDefault()).format(checkInTime!!) else "--:--",
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Text(
                            text = if (hasCheckedIn) "Online" else "--",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Gray
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(end = 40.dp)) {
                        Text(
                            text = if (hasCheckedOut && checkOutTime != null) SimpleDateFormat("HH:mm", Locale.getDefault()).format(checkOutTime!!) else "--:--",
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Text(
                            text = if (hasCheckedOut) "Offline" else "--",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = { if (!hasCheckedIn) viewModel.startCheckIn() },
                        modifier = Modifier.weight(1f).height(45.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (hasCheckedIn) Color(0xFF808080) else Color(0xFF000000)),
                        enabled = !hasCheckedIn
                    ) {
                        Text(text = "Check-In", fontSize = 18.sp, color = Color.White, fontWeight = FontWeight.Medium)
                    }
                    Spacer(modifier = Modifier.width(40.dp))
                    Button(
                        onClick = { if (hasCheckedIn && !hasCheckedOut) viewModel.startCheckOut() },
                        modifier = Modifier.weight(1f).height(45.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (hasCheckedOut || !hasCheckedIn) Color(0xFF808080) else Color(0xFF000000)),
                        enabled = hasCheckedIn && !hasCheckedOut
                    ) {
                        Text(text = "Check-Out", fontSize = 18.sp, color = Color.White, fontWeight = FontWeight.Medium)
                    }
                }

                Spacer(modifier = Modifier.height(34.dp))

                Column(modifier = Modifier.fillMaxWidth()) {
                    MenuOption(
                        icon = Icons.Default.History,
                        title = "Presence History",
                        isSelected = selectedIndex == 0,
                        onClick = { selectedIndex = 0; navController.navigate("History") }
                    )
                    MenuOption(
                        icon = Icons.Default.AreaChart,
                        title = "Average Working Hours",
                        isSelected = selectedIndex == 1,
                        onClick = { selectedIndex = 1; navController.navigate("AverageWorkingHours") }
                    )
                    MenuOption(
                        icon = Icons.Default.Schedule,
                        title = "Late",
                        isSelected = selectedIndex == 2,
                        onClick = { selectedIndex = 2; navController.navigate("LateWorkingHours") }
                    )
                }
            }
        }
    }
}

// HELPER COMPOSABLES & FUNCTIONS
fun captureImageAndProcess(
    imageCapture: ImageCapture,
    executor: ExecutorService,
    onImageCaptured: (ByteArray) -> Unit,
    onError: (ImageCaptureException) -> Unit
) {
    // Sử dụng cách đơn giản nhất - OutputFileOptions
    val outputStream = ByteArrayOutputStream()
    val outputFileOptions = ImageCapture.OutputFileOptions.Builder(outputStream).build()

    imageCapture.takePicture(
        outputFileOptions,
        executor,
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                try {
                    val imageBytes = outputStream.toByteArray()
                    Log.d("ImageCapture", "Image captured - size: ${imageBytes.size} bytes")
                    onImageCaptured(imageBytes)
                } catch (e: Exception) {
                    Log.e("ImageCapture", "Error processing image: ${e.message}", e)
                    onError(
                        ImageCaptureException(
                            ImageCapture.ERROR_UNKNOWN,
                            "Chuyển đổi ảnh thất bại: ${e.message}",
                            e
                        )
                    )
                }
            }
            override fun onError(exception: ImageCaptureException) {
                Log.e("CameraCapture", "Photo capture failed: ${exception.message}", exception)
                onError(exception)
            }
        }
    )
}

@Composable
fun SuccessCheckmark() {
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "success_scale"
    )
    Box(
        modifier = Modifier.size(120.dp).scale(scale).background(Color.Green, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = Icons.Default.Check, contentDescription = "Success", tint = Color.White, modifier = Modifier.size(60.dp))
    }
}

@Composable
fun FailureX() {
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "failure_scale"
    )
    Box(
        modifier = Modifier.size(120.dp).scale(scale).background(Color.Red, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = Icons.Default.Close, contentDescription = "Failure", tint = Color.White, modifier = Modifier.size(60.dp))
    }
}

@Composable
fun MenuOption(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .padding(vertical = 8.dp)
            .background(color = Color(0xFFBDBDBD), shape = RoundedCornerShape(3.dp))
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isSelected) {
            Box(modifier = Modifier.width(2.dp).fillMaxHeight().background(Color.Black))
        } else {
            Spacer(modifier = Modifier.width(2.dp))
        }
        Spacer(modifier = Modifier.width(2.dp))
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(35.dp).padding(start = 10.dp), tint = Color(0xFF000000))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = title, fontSize = 18.sp, color = Color(0xFF000000), fontWeight = FontWeight.Medium)
    }
}

@Composable
fun CircularProgressIndicator(
    progress: Float,
    workingTime: WorkingTime,
    modifier: Modifier = Modifier,
    size: Int = 240,
    strokeWidth: Float = 7f,
    strokeWidthForeground: Float = 28f,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress / 100f,
        animationSpec = tween(durationMillis = 1000, easing = EaseInOutCubic),
        label = "progress"
    )
    val hasCheckedIn by viewModel.hasCheckedIn
    val currentTime by viewModel.currentTime

    Box(
        modifier = modifier.size(size.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = this.center
            val radius = size.dp.toPx() / 2 - strokeWidth / 2
            drawCircle(color = Color(0xFFAFB1B6), radius = radius, center = center, style = Stroke(width = strokeWidth))
            val sweepAngle = animatedProgress * 360f
            val progressColor = Color(0xFF000000)
            drawArc(color = progressColor, startAngle = -90f, sweepAngle = sweepAngle, useCenter = false, style = Stroke(width = strokeWidthForeground, cap = StrokeCap.Round))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if(hasCheckedIn) "Working hours" else "Time shows",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF000000),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(15.dp))
            Text(
                text = if (hasCheckedIn) String.format("%02d : %02d", workingTime.hours, workingTime.minutes) else SimpleDateFormat("HH:mm", Locale.getDefault()).format(currentTime),
                fontSize = 52.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${String.format("%.0f", progress)}%",
                fontSize = 14.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun CheckInTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF424242),
            primaryContainer = Color(0xFFF5F5F5),
            secondary = Color(0xFF757575),
            background = Color(0xFFF5F5F5),
            surface = Color.White,
            onPrimary = Color.White,
            onSecondary = Color.White,
            onBackground = Color.Black,
            onSurface = Color.Black,
        ),
        content = content
    )
}*/