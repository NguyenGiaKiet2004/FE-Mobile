package com.example.id_face_app.presentation.screens

import android.Manifest
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.graphics.Matrix
import android.graphics.Rect
import android.graphics.YuvImage
import android.net.Uri
import android.util.Base64
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.id_face_app.presentation.viewmodels.RegisterViewModel
import kotlinx.coroutines.flow.collectLatest
import java.io.ByteArrayOutputStream
import java.util.concurrent.Executor
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@Composable
fun PhotoInputScreen(
    navController: NavController,
    // ViewModel được chia sẻ từ RegisterScreen, Hilt sẽ quản lý instance này
    viewModel: RegisterViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    // Lắng nghe các sự kiện một lần từ ViewModel (như kết quả đăng ký)
    LaunchedEffect(Unit) {
        viewModel.eventFlow.collectLatest { result ->
            Toast.makeText(context, result.message, Toast.LENGTH_LONG).show()
            if (result.success) {
                // Thay "login" bằng route của màn hình đăng nhập
                // và "register_flow" bằng tên route của nav graph đăng ký (nếu có)
                navController.navigate("login") {
                    popUpTo("register_flow") { inclusive = true }
                }
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? -> viewModel.selectImageFromGallery(uri) }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header with back button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Quay lại",
                    tint = Color.Black
                )
            }
            Text(
                text = "Chụp ảnh đăng ký",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.width(48.dp)) // Để cân bằng với nút back
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Hiển thị tóm tắt thông tin người dùng từ ViewModel
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Thông tin đăng ký:",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Mã NV: ${uiState.formData.idStaff}", fontSize = 14.sp, color = Color.Gray)
                Text("Tên: ${uiState.formData.username}", fontSize = 14.sp, color = Color.Gray)
                Text("Email: ${uiState.formData.email}", fontSize = 14.sp, color = Color.Gray)
                Text("SĐT: ${uiState.formData.phone}", fontSize = 14.sp, color = Color.Gray)
                Text("Địa chỉ: ${uiState.formData.diaChi}", fontSize = 14.sp, color = Color.Gray)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Khung xem trước ảnh
        Box(
            modifier = Modifier
                .size(250.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.LightGray),
            contentAlignment = Alignment.Center
        ) {
            when {
                uiState.selectedImageUri != null -> {
                    Image(
                        painter = rememberAsyncImagePainter(uiState.selectedImageUri),
                        contentDescription = "Selected Image",
                        modifier = Modifier.fillMaxSize()
                    )
                }
                uiState.capturedImageBase64 != null -> {
                    val decodedBitmap = remember(uiState.capturedImageBase64) {
                        try {
                            val imageBytes = Base64.decode(uiState.capturedImageBase64, Base64.DEFAULT)
                            BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                        } catch (e: Exception) {
                            Log.e("PhotoInputScreen", "Failed to decode captured image", e)
                            null
                        }
                    }
                    decodedBitmap?.let {
                        Image(
                            bitmap = it.asImageBitmap(),
                            contentDescription = "Captured Image",
                            modifier = Modifier.fillMaxSize()
                        )
                    } ?: run {
                        Text("Lỗi hiển thị ảnh", color = Color.Red)
                    }
                }
                else -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Image Placeholder",
                            modifier = Modifier.size(80.dp),
                            tint = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Chưa có ảnh",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Các nút chức năng
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = viewModel::startCamera,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF18191A))
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = "Camera", tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Chụp ảnh", color = Color.White)
            }

            Button(
                onClick = { galleryLauncher.launch("image/*") },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF18191A))
            ) {
                Icon(Icons.Default.PhotoLibrary, contentDescription = "Gallery", tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Thư viện", color = Color.White)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Nút đăng ký cuối cùng
        Button(
            onClick = { viewModel.registerUser(context) },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(28.dp),
            enabled = !uiState.isProcessing && (uiState.selectedImageUri != null || uiState.capturedImageBase64 != null),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF18191A))
        ) {
            if (uiState.isProcessing) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Đang đăng ký...",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            } else {
                Text(
                    text = "Hoàn tất đăng ký",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    // Dialog Camera
    if (uiState.showCamera) {
        Dialog(
            onDismissRequest = viewModel::closeCamera,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            CameraScreen(viewModel = viewModel)
        }
    }
}

@Composable
fun CameraScreen(viewModel: RegisterViewModel) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraExecutor: ExecutorService = remember { Executors.newSingleThreadExecutor() }
    val imageCapture = remember { ImageCapture.Builder().build() }
    var isCapturing by remember { mutableStateOf(false) }
    var isCameraReady by remember { mutableStateOf(false) }
    val uiState by viewModel.uiState.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        viewModel.onCameraPermissionResult(isGranted)
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (uiState.cameraPermissionGranted) {
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also {
                            it.setSurfaceProvider(previewView.surfaceProvider)
                        }
                        val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
                        try {
                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview, imageCapture)
                            isCameraReady = true
                        } catch (exc: Exception) {
                            Log.e("CameraScreen", "Use case binding failed", exc)
                            isCameraReady = false
                        }
                    }, ContextCompat.getMainExecutor(ctx))
                    previewView
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        CameraOverlayUI(
            viewModel = viewModel,
            isCapturing = isCapturing,
            isCameraReady = isCameraReady,
            onCaptureClick = {
                isCapturing = true
                captureImage(
                    imageCapture = imageCapture,
                    executor = cameraExecutor,
                    onImageCaptured = { base64 ->
                        viewModel.onImageCaptured(base64)
                        isCapturing = false
                    },
                    onError = {
                        // ViewModel sẽ tự xử lý việc hiển thị lỗi qua eventFlow
                        isCapturing = false
                    }
                )
            }
        )
    }

    DisposableEffect(Unit) {
        onDispose { cameraExecutor.shutdown() }
    }
}

@Composable
private fun CameraOverlayUI(
    viewModel: RegisterViewModel,
    isCapturing: Boolean,
    isCameraReady: Boolean,
    onCaptureClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = viewModel::closeCamera) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Đóng", tint = Color.White)
            }
            Text("Đăng ký khuôn mặt", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.size(48.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(300.dp)) {
                drawCircle(color = Color.White.copy(alpha = 0.7f), style = Stroke(width = 5.dp.toPx()))
            }
            if (uiState.waitingForPermission) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Color.White)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Đang chờ quyền camera...", color = Color.White)
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = 32.dp)
        ) {
            Text(
                text = "Căn chỉnh khuôn mặt trong khung tròn",
                color = Color.White,
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Box(
                modifier = Modifier.size(80.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isCapturing) {
                    CircularProgressIndicator(modifier = Modifier.fillMaxSize(), color = Color.White)
                } else {
                    IconButton(
                        onClick = onCaptureClick,
                        enabled = isCameraReady && !isCapturing,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val buttonColor = if (isCameraReady) Color.White else Color.Gray
                            drawCircle(color = buttonColor, radius = 38.dp.toPx())
                            drawCircle(
                                color = Color.Black.copy(alpha = 0.5f),
                                radius = 35.dp.toPx(),
                                style = Stroke(width = 3.dp.toPx())
                            )
                        }
                    }
                }
            }
        }
    }
}

//private fun captureImage(
//    imageCapture: ImageCapture,
//    executor: Executor,
//    onImageCaptured: (String) -> Unit,
//    onError: (ImageCaptureException) -> Unit
//) {
//    imageCapture.takePicture(executor, object : ImageCapture.OnImageCapturedCallback() {
//        override fun onCaptureSuccess(image: ImageProxy) {
//            try {
//                val base64String = imageProxyToBase64(image)
//                if (base64String != null) {
//                    onImageCaptured(base64String)
//                } else {
//                    onError(ImageCaptureException(ImageCapture.ERROR_UNKNOWN, "Chuyển đổi ảnh thất bại.", null))
//                }
//            } catch (e: Exception) {
//                onError(ImageCaptureException(ImageCapture.ERROR_UNKNOWN, "Xử lý ảnh thất bại: ${e.message}", e))
//            } finally {
//                image.close()
//            }
//        }
//
//        override fun onError(exception: ImageCaptureException) {
//            Log.e("CameraCapture", "Photo capture failed: ${exception.message}", exception)
//            onError(exception)
//        }
//    })
//}
//
//private fun imageProxyToBase64(image: ImageProxy): String? {
//    if (image.format != ImageFormat.YUV_420_888) {
//        Log.e("ImageConverter", "Unsupported image format: ${image.format}")
//        return null
//    }
//
//    val yBuffer = image.planes[0].buffer
//    val uBuffer = image.planes[1].buffer
//    val vBuffer = image.planes[2].buffer
//
//    val ySize = yBuffer.remaining()
//    val uSize = uBuffer.remaining()
//    val vSize = vBuffer.remaining()
//
//    val nv21 = ByteArray(ySize + uSize + vSize)
//
//    yBuffer.get(nv21, 0, ySize)
//    vBuffer.get(nv21, ySize, vSize)
//    uBuffer.get(nv21, ySize + vSize, uSize)
//
//    val yuvImage = YuvImage(nv21, ImageFormat.NV21, image.width, image.height, null)
//    val out = ByteArrayOutputStream()
//    yuvImage.compressToJpeg(Rect(0, 0, yuvImage.width, yuvImage.height), 100, out)
//    val imageBytes = out.toByteArray()
//    val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
//
//    val matrix = Matrix().apply {
//        postRotate(image.imageInfo.rotationDegrees.toFloat())
//        // Lật ảnh theo chiều ngang cho camera trước
//        postScale(-1f, 1f, bitmap.width / 2f, bitmap.height / 2f)
//    }
//    val rotatedBitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
//
//    val outputStream = ByteArrayOutputStream()
//    rotatedBitmap.compress(Bitmap.CompressFormat.JPEG, 85, outputStream)
//    val compressedBytes = outputStream.toByteArray()
//    return Base64.encodeToString(compressedBytes, Base64.DEFAULT)
//}
private fun captureImage(
    imageCapture: ImageCapture,
    executor: Executor,
    onImageCaptured: (String) -> Unit,
    onError: (ImageCaptureException) -> Unit,
    isFrontCamera: Boolean = true
) {
    // Thử cách đơn giản nhất trước - OutputFileOptions
    val outputStream = ByteArrayOutputStream()
    val outputFileOptions = ImageCapture.OutputFileOptions.Builder(outputStream).build()

    imageCapture.takePicture(
        outputFileOptions,
        executor,
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                try {
                    val imageBytes = outputStream.toByteArray()
                    val base64String = Base64.encodeToString(imageBytes, Base64.DEFAULT)
                    Log.d("ImageCapture", "Image captured - size: ${imageBytes.size} bytes")
                    onImageCaptured(base64String)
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


/**
 * Chuyển ImageProxy sang Base64 với xử lý hướng ảnh đúng cách
 * Sử dụng cách đơn giản và an toàn hơn
 */
private fun imageProxyToBase64(image: ImageProxy, isFrontCamera: Boolean): String? {
    return try {
        // Sử dụng cách đơn giản hơn - chỉ lấy plane đầu tiên
        val planeProxy = image.planes[0]
        val buffer = planeProxy.buffer
        val bytes = ByteArray(buffer.remaining())
        buffer.get(bytes)
        
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        if (bitmap == null) {
            Log.e("ImageConverter", "Failed to decode bitmap")
            return null
        }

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
        rotatedBitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream)
        val compressedBytes = outputStream.toByteArray()
        
        Log.d("ImageConverter", "Image processed - size: ${compressedBytes.size} bytes")
        Base64.encodeToString(compressedBytes, Base64.DEFAULT)
    } catch (e: Exception) {
        Log.e("ImageConverter", "Lỗi convert ảnh: ${e.message}", e)
        null
    }
}
