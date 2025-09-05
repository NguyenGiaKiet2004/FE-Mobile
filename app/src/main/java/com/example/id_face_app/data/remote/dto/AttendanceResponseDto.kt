package com.example.id_face_app.data.remote.dto

import com.google.gson.annotations.SerializedName
import java.util.Date

data class AttendanceResponseDto(
    val message: String,
    @SerializedName("record_id")
    val recordId: Int
)

data class AttendanceRecordDto(
    @SerializedName("record_id")
    val recordId: Int,
    @SerializedName("user_id")
    val userId: Int,
    @SerializedName("check_in_time")
    val checkInTime: String?, // Chuyển sang String để khớp với backend
    @SerializedName("check_out_time")
    val checkOutTime: String?, // Chuyển sang String để khớp với backend
    @SerializedName("status")
    val status: String,
    @SerializedName("record_date")
    val recordDate: String
)

data class WorkingHoursDto(
    val dailyHours: Map<String, Double>
)