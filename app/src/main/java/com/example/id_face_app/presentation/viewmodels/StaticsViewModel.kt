package com.example.id_face_app.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.id_face_app.data.remote.dto.AttendanceRecordDto
import com.example.id_face_app.domain.repository.AttendanceRepository
import com.example.id_face_app.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject

data class AverageHoursUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val workingHours: List<WorkData> = emptyList()
)

data class WorkData(
    val day: String,
    val hours: Float
)

@HiltViewModel
class StaticsViewModel @Inject constructor(
    private val attendanceRepository: AttendanceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AverageHoursUiState())
    val uiState: StateFlow<AverageHoursUiState> = _uiState

    fun loadWorkingHours(token: String) {
        viewModelScope.launch {
            _uiState.value = AverageHoursUiState(isLoading = true)

            when (val result = attendanceRepository.getAttendanceHistory(token, null, null, null)) {
                is Result.Success -> {
                    val records = result.data
                    val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
                    val outputDate = SimpleDateFormat("d MMM", Locale.getDefault())

                    val data = records.mapNotNull { record: AttendanceRecordDto ->
                        try {
                            val checkIn = record.checkInTime?.let { sdf.parse(it) }
                            val checkOut = record.checkOutTime?.let { sdf.parse(it) }

                            if (checkIn != null && checkOut != null && checkOut.after(checkIn)) {
                                val hours = ((checkOut.time - checkIn.time).toFloat()) / (1000 * 60 * 60)
                                WorkData(
                                    day = outputDate.format(checkIn),
                                    hours = hours
                                )
                            } else null
                        } catch (e: Exception) {
                            null
                        }
                    }

                    _uiState.value = AverageHoursUiState(workingHours = data)
                }

                is Result.Error -> {
                    _uiState.value = AverageHoursUiState(error = result.message)
                }
            }
        }
    }
}

/*
package com.example.id_face_app.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.id_face_app.data.remote.dto.AttendanceRecordDto
import com.example.id_face_app.domain.repository.AttendanceRepository
import com.example.id_face_app.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject

data class AverageHoursUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val workingHours: List<WorkData> = emptyList()
)

data class WorkData(
    val day: String,
    val hours: Float
)

@HiltViewModel
class StaticsViewModel @Inject constructor(
    private val attendanceRepository: AttendanceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AverageHoursUiState())
    val uiState: StateFlow<AverageHoursUiState> = _uiState

    fun loadWorkingHours(token: String) {
        viewModelScope.launch {
            _uiState.value = AverageHoursUiState(isLoading = true)

            when (val result = attendanceRepository.getAttendanceHistory(token, null, null, null)) {
                is Result.Success -> {
                    val records = result.data
                    val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
                    val outputDate = SimpleDateFormat("d MMM", Locale.getDefault())

                    val data = records.mapNotNull { record: AttendanceRecordDto ->
                        try {
                            val checkIn = record.checkInTime?.let { sdf.parse(it) }
                            val checkOut = record.checkOutTime?.let { sdf.parse(it) }

                            if (checkIn != null && checkOut != null) {
                                val hours = ((checkOut.time - checkIn.time) / (1000 * 60 * 60)).toFloat()
                                WorkData(
                                    day = outputDate.format(sdf.parse(record.checkInTime!!)),
                                    hours = hours
                                )
                            } else null
                        } catch (e: Exception) {
                            null
                        }
                    }

                    _uiState.value = AverageHoursUiState(workingHours = data)
                }

                is Result.Error -> {
                    _uiState.value = AverageHoursUiState(error = result.message)
                }
            }
        }
    }
}
*/
