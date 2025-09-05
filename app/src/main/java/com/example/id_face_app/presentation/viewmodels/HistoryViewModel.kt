package com.example.id_face_app.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.id_face_app.data.remote.dto.AttendanceRecordDto
import com.example.id_face_app.domain.repository.AttendanceRepository
import com.example.id_face_app.util.Result
import com.example.id_face_app.util.TokenManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

data class HistoryUiState(
    val attendanceRecords: List<AttendanceRecordDto> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val fromDate: String = "",
    val toDate: String = "",
    val statusFilter: String? = null
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val attendanceRepository: AttendanceRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        // Thiết lập ngày mặc định
        val calendar = Calendar.getInstance()
        val toDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
        calendar.add(Calendar.MONTH, -1) // Lấy lịch sử 1 tháng
        val fromDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)

        _uiState.update { it.copy(fromDate = fromDate, toDate = toDate) }
        loadHistory()
    }

    fun loadHistory() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val token = tokenManager.getToken()
            if (token.isNullOrBlank()) {
                _uiState.update { it.copy(errorMessage = "Token không tồn tại.", isLoading = false) }
                return@launch
            }

            val result = attendanceRepository.getAttendanceHistory(
                token,
                _uiState.value.fromDate,
                _uiState.value.toDate,
                _uiState.value.statusFilter
            )

            when(result) {
                is Result.Success -> {
                    _uiState.update { it.copy(attendanceRecords = result.data, isLoading = false, errorMessage = null) }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(errorMessage = result.message, isLoading = false) }
                }
            }
        }
    }

    fun onDateRangeChanged(fromDate: String, toDate: String) {
        _uiState.update { it.copy(fromDate = fromDate, toDate = toDate) }
        loadHistory()
    }

    fun loadLateRecords() {
        _uiState.update { it.copy(statusFilter = "late") }
        loadHistory()
    }
}