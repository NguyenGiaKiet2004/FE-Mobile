package com.example.id_face_app.presentation.viewmodels

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.id_face_app.data.remote.dto.UserProfileDto
import com.example.id_face_app.domain.repository.AttendanceRepository
import com.example.id_face_app.domain.repository.FaceRecognitionRepository
import com.example.id_face_app.domain.repository.UserRepository
import com.example.id_face_app.presentation.screens.WorkingTime
import com.example.id_face_app.util.Result
import com.example.id_face_app.util.TokenManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.*
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val attendanceRepository: AttendanceRepository,
    private val faceRecognitionRepository: FaceRecognitionRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    // --- User and Attendance State ---
    private val _userProfile = mutableStateOf<UserProfileDto?>(null)
    val userProfile: State<UserProfileDto?> = _userProfile

    private val _checkInTime = mutableStateOf<Date?>(null)
    val checkInTime: State<Date?> = _checkInTime

    private val _checkOutTime = mutableStateOf<Date?>(null)
    val checkOutTime: State<Date?> = _checkOutTime

    private val _hasCheckedIn = mutableStateOf(false)
    val hasCheckedIn: State<Boolean> = _hasCheckedIn

    private val _hasCheckedOut = mutableStateOf(false)
    val hasCheckedOut: State<Boolean> = _hasCheckedOut

    // --- UI State ---
    private val _currentTime = mutableStateOf(Date())
    val currentTime: State<Date> = _currentTime

    private val _showCamera = mutableStateOf(false)
    val showCamera: State<Boolean> = _showCamera

    private val _isProcessing = mutableStateOf(false)
    val isProcessing: State<Boolean> = _isProcessing

    private val _showSuccessAnimation = mutableStateOf(false)
    val showSuccessAnimation: State<Boolean> = _showSuccessAnimation

    private val _showFailureAnimation = mutableStateOf(false)
    val showFailureAnimation: State<Boolean> = _showFailureAnimation

    private val _isCheckingOut = mutableStateOf(false)
    val isCheckingOut: State<Boolean> = _isCheckingOut

    private val _cameraPermissionGranted = mutableStateOf(false)
    val cameraPermissionGranted: State<Boolean> = _cameraPermissionGranted

    private val _waitingForPermission = mutableStateOf(false)
    val waitingForPermission: State<Boolean> = _waitingForPermission

    private val _triggerCapture = mutableStateOf(false)
    val triggerCapture: State<Boolean> = _triggerCapture

    private val userToken = tokenManager.getToken()

    init {
        if (!userToken.isNullOrBlank()) {
            fetchUserProfile()
        } else {
            Log.e("HomeViewModel", "Token is null, cannot fetch data.")
        }
    }

    private fun fetchUserProfile() {
        viewModelScope.launch {
            val result = userRepository.getUserProfile(userToken!!)
            if (result is Result.Success) {
                _userProfile.value = result.data
            }
        }
    }

    fun processCapturedImage(imageBytes: ByteArray) {
        // Reset trigger so it can be called again
        _triggerCapture.value = false

        viewModelScope.launch {
            _isProcessing.value = true
            val userId = _userProfile.value?.userId
            if (userToken.isNullOrBlank() || userId.isNullOrBlank()) {
                handleApiFailure("Không tìm thấy thông tin người dùng hoặc token.")
                return@launch
            }

            when (val verificationResult = faceRecognitionRepository.verifyFace(userToken, userId, imageBytes)) {
                is Result.Success -> {
                    Log.d("HomeViewModel", "Verification result: success=${verificationResult.data.success}, message=${verificationResult.data.message}")
                    if (verificationResult.data.success) {
                        if (_isCheckingOut.value) performCheckOut() else performCheckIn()
                    } else {
                        handleApiFailure("Xác minh khuôn mặt thất bại: ${verificationResult.data.message}")
                    }
                }
                is Result.Error -> {
                    Log.e("HomeViewModel", "Verification error: ${verificationResult.message}")
                    handleApiFailure(verificationResult.message)
                }
            }
        }
    }

    private fun performCheckIn() {
        viewModelScope.launch {
            if (userToken.isNullOrBlank()) return@launch
            when (val result = attendanceRepository.checkIn(userToken)) {
                is Result.Success -> {
                    handleApiSuccess()
                    _checkInTime.value = Date()
                    _hasCheckedIn.value = true
                }
                is Result.Error -> handleApiFailure(result.message)
            }
        }
    }

    private fun performCheckOut() {
        viewModelScope.launch {
            if (userToken.isNullOrBlank()) return@launch
            when (val result = attendanceRepository.checkOut(userToken)) {
                is Result.Success -> {
                    handleApiSuccess()
                    _checkOutTime.value = Date()
                    _hasCheckedOut.value = true
                }
                is Result.Error -> handleApiFailure(result.message)
            }
        }
    }

    private suspend fun handleApiSuccess() {
        _isProcessing.value = false
        _showSuccessAnimation.value = true
        delay(2000)
        closeCamera()
    }

    private suspend fun handleApiFailure(message: String) {
        Log.e("HomeViewModel", message)
        _isProcessing.value = false
        _showFailureAnimation.value = true
    }

    fun resetForRetry() {
        _showFailureAnimation.value = false
        _isProcessing.value = false
        _triggerCapture.value = true
    }

    fun startCheckIn() {
        _showCamera.value = true
        _isCheckingOut.value = false
        _waitingForPermission.value = true
        resetAnimations()
    }

    fun startCheckOut() {
        _showCamera.value = true
        _isCheckingOut.value = true
        _waitingForPermission.value = true
        resetAnimations()
    }

    fun onCameraPermissionGranted() {
        _cameraPermissionGranted.value = true
        _waitingForPermission.value = false
        _triggerCapture.value = true
    }

    fun closeCamera() {
        _showCamera.value = false
        resetAnimations()
        _waitingForPermission.value = false
    }

    private fun resetAnimations() {
        _showSuccessAnimation.value = false
        _showFailureAnimation.value = false
        _isProcessing.value = false
        _triggerCapture.value = false
    }

    fun updateCurrentTime() {
        _currentTime.value = Date()
    }

    fun getWorkingTime(): WorkingTime {
        val checkIn = _checkInTime.value ?: return WorkingTime(0, 0, 0, 0)
        val current = _currentTime.value

        val diff = current.time - checkIn.time
        val hours = (diff / (1000 * 60 * 60)).toInt()
        val minutes = ((diff % (1000 * 60 * 60)) / (1000 * 60)).toInt()
        val seconds = ((diff % (1000 * 60)) / 1000).toInt()
        val totalMinutes = (diff / (1000 * 60)).toInt()

        return WorkingTime(hours, minutes, seconds, totalMinutes)
    }

    fun resetAnimationsAndContinue() {
        // 👉 Dùng khi hiển thị animation thành công xong
        //    Ở đây mình không cần mở lại camera vì trong handleApiSuccess()
        //    đã auto closeCamera() sau 2 giây.
        _showSuccessAnimation.value = false
        _isProcessing.value = false
        _triggerCapture.value = false
    }
    fun showFailureAndRetry() {
        // 👉 Dùng khi chụp ảnh thất bại (ImageCapture lỗi, không gửi được ảnh)
        //    Khác với handleApiFailure (lỗi xác thực từ backend).
        _showFailureAnimation.value = true
        _isProcessing.value = false

        // Sau 2 giây, sẽ gọi resetAnimationsAndRetry() để thử lại
        viewModelScope.launch {
            delay(2000)
            resetAnimationsAndRetry()
        }
    }

    fun resetAnimationsAndRetry() {
        // 👉 Reset trạng thái sau khi thất bại để thử lại chụp
        _showFailureAnimation.value = false
        _isProcessing.value = false
        _triggerCapture.value = true  // Cho phép CameraScreen tự động chụp lại
    }
}
