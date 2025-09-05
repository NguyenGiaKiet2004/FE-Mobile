package com.example.id_face_app.domain.repository

import com.example.id_face_app.data.remote.dto.AttendanceRecordDto
import com.example.id_face_app.data.remote.dto.AttendanceResponseDto
import com.example.id_face_app.data.remote.dto.WorkingHoursDto
import com.example.id_face_app.util.Result
import java.time.LocalDate

interface AttendanceRepository {
    suspend fun checkIn(token: String): Result<AttendanceResponseDto>
    suspend fun checkOut(token: String): Result<AttendanceResponseDto>
    suspend fun getAttendanceHistory(
        token: String,
        startDate: String?,
        endDate: String?,
        status: String?
    ): Result<List<AttendanceRecordDto>>
    //    suspend fun getAttendanceHistory(token: String, startDate: LocalDate?, endDate: LocalDate?, status: String?): List<AttendanceRecordDto>
    suspend fun getDailyWorkingHours(token: String, startDate: LocalDate?, endDate: LocalDate?): WorkingHoursDto?
    suspend fun getTodayAttendance(token: String): AttendanceRecordDto?
}