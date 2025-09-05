package com.example.id_face_app.presentation.viewmodels

import android.content.Context
import android.net.Uri
import android.util.Base64
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.id_face_app.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.InputStream
import javax.inject.Inject

// --- Data Classes ---
data class RegisterFormData(
    val idStaff: String = "",
    val username: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val diaChi: String = ""
)

data class RegisterResult(val success: Boolean, val message: String)

// --- UI State ---
data class RegisterUIState(
    val formData: RegisterFormData = RegisterFormData(),
    val selectedImageUri: Uri? = null,
    val capturedImageBase64: String? = null,
    val showCamera: Boolean = false,
    val isProcessing: Boolean = false,
    val cameraPermissionGranted: Boolean = false,
    val waitingForPermission: Boolean = false
)

// --- ViewModel ---
@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUIState())
    val uiState: StateFlow<RegisterUIState> = _uiState.asStateFlow()

    private val _eventFlow = MutableSharedFlow<RegisterResult>()
    val eventFlow = _eventFlow.asSharedFlow()

    fun updateFormData(newData: RegisterFormData) {
        _uiState.update { it.copy(formData = newData) }
    }

    fun selectImageFromGallery(uri: Uri?) {
        if (uri != null) {
            _uiState.update {
                it.copy(selectedImageUri = uri, capturedImageBase64 = null)
            }
        }
    }

    fun onImageCaptured(base64Image: String) {
        _uiState.update {
            it.copy(capturedImageBase64 = base64Image, selectedImageUri = null, showCamera = false)
        }
    }

    fun startCamera() {
        _uiState.update { it.copy(waitingForPermission = true, showCamera = true) }
    }

    fun closeCamera() {
        _uiState.update { it.copy(showCamera = false) }
    }

    fun onCameraPermissionResult(isGranted: Boolean) {
        _uiState.update { it.copy(waitingForPermission = false, cameraPermissionGranted = isGranted) }
        if (!isGranted) {
            viewModelScope.launch {
                _eventFlow.emit(RegisterResult(false, "Quyền camera bị từ chối."))
            }
            closeCamera()
        }
    }

    fun registerUser(context: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessing = true) }

            val currentState = _uiState.value
            if (currentState.formData.password != currentState.formData.confirmPassword) {
                _eventFlow.emit(RegisterResult(false, "Mật khẩu xác nhận không khớp."))
                _uiState.update { it.copy(isProcessing = false) }
                return@launch
            }

            val imageBase64 = currentState.capturedImageBase64 ?: uriToBase64(context, currentState.selectedImageUri)

            if (imageBase64 == null) {
                _eventFlow.emit(RegisterResult(false, "Vui lòng chọn hoặc chụp ảnh."))
                _uiState.update { it.copy(isProcessing = false) }
                return@launch
            }

            val result = userRepository.registerUser(currentState.formData, imageBase64)
            _eventFlow.emit(result)

            _uiState.update { it.copy(isProcessing = false) }
        }
    }

    private fun uriToBase64(context: Context, uri: Uri?): String? {
        if (uri == null) return null
        return try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            val bytes = inputStream?.readBytes()
            inputStream?.close()
            bytes?.let { Base64.encodeToString(it, Base64.DEFAULT) }
        } catch (e: Exception) {
            viewModelScope.launch {
                _eventFlow.emit(RegisterResult(false, "Lỗi xử lý ảnh từ thư viện."))
            }
            null
        }
    }
}