package com.example.id_face_app.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.id_face_app.domain.repository.AuthRepository
import com.example.id_face_app.util.TokenManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// --- State Definitions ---
sealed interface LoginProcessState {
    object Idle : LoginProcessState
    object Loading : LoginProcessState
    data class Success(val token: String) : LoginProcessState
    data class Error(val message: String) : LoginProcessState
}

data class LoginUIState(
    val email: String = "",
    val password: String = "",
    val loginProcessState: LoginProcessState = LoginProcessState.Idle
)

// --- ViewModel ---
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val tokenManager: TokenManager // Inject ở đây
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUIState())
    val uiState: StateFlow<LoginUIState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password) }
    }

    fun loginUser() {
        viewModelScope.launch {
            _uiState.update { it.copy(loginProcessState = LoginProcessState.Loading) }
            val token = authRepository.login(_uiState.value.email, _uiState.value.password)

            // Kiểm tra token hợp lệ
            if (token != null && !token.contains("error", ignoreCase = true)) {
                // Lưu token trước khi cập nhật UI
                tokenManager.saveToken(token)

                // Cập nhật UI về trạng thái thành công
                _uiState.update { it.copy(loginProcessState = LoginProcessState.Success(token)) }
            } else {
                // Cập nhật UI về trạng thái lỗi
                _uiState.update { it.copy(loginProcessState = LoginProcessState.Error("Tên đăng nhập hoặc mật khẩu không đúng")) }
            }
        }
    }
}