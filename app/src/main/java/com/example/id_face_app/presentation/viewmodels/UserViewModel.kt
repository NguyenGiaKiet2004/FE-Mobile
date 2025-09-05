package com.example.id_face_app.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.id_face_app.data.remote.dto.UserProfileDto
import com.example.id_face_app.domain.repository.UserRepository
import com.example.id_face_app.util.Result
import com.example.id_face_app.util.TokenManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class UserUIState(
    val userProfile: UserProfileDto? = null,
    val isLoading: Boolean = false,
    val isEditing: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class UserViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserUIState())
    val uiState: StateFlow<UserUIState> = _uiState.asStateFlow()

    init {
        loadUserProfile()
    }

    fun loadUserProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val token = tokenManager.getToken()
            if (token.isNullOrBlank()) {
                _uiState.update { it.copy(errorMessage = "Token không tồn tại. Vui lòng đăng nhập lại.", isLoading = false) }
                return@launch
            }
            val result = userRepository.getUserProfile(token)
            when (result) {
                is Result.Success -> {
                    _uiState.update { it.copy(userProfile = result.data, isLoading = false) }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(errorMessage = result.message, isLoading = false) }
                }
            }
        }
    }

    fun onEditClick() {
        _uiState.update { it.copy(isEditing = true) }
    }

    fun onCancelClick() {
        // Tải lại dữ liệu gốc từ server để hủy các thay đổi
        loadUserProfile()
        _uiState.update { it.copy(isEditing = false) }
    }

    fun onSaveClick() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val token = tokenManager.getToken()
            val currentProfile = _uiState.value.userProfile

            if (token.isNullOrBlank() || currentProfile == null) {
                _uiState.update { it.copy(errorMessage = "Lỗi: Không có token hoặc dữ liệu người dùng.", isLoading = false) }
                return@launch
            }

            val result = userRepository.updateUserProfile(token, currentProfile)

            when(result) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            userProfile = result.data,
                            isEditing = false,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            errorMessage = result.message,
                            isLoading = false
                        )
                    }
                }
            }
        }
    }

    fun updateFullName(newName: String) {
        _uiState.update { it.copy(userProfile = it.userProfile?.copy(fullName = newName)) }
    }

    fun updatePhoneNumber(newPhone: String) {
        _uiState.update { it.copy(userProfile = it.userProfile?.copy(phoneNumber = newPhone)) }
    }

    fun updateAddress(newAddress: String) {
        _uiState.update { it.copy(userProfile = it.userProfile?.copy(address = newAddress)) }
    }
}