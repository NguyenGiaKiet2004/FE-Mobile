package com.example.id_face_app.data.remote.dto

import com.google.gson.annotations.SerializedName

// DTO cho API lấy thông tin người dùng
data class UserProfileDto(
    @SerializedName("user_id")
    val userId: String,
    @SerializedName("employee_id")
    val employeeId: String,
    @SerializedName("full_name")
    val fullName: String,
    val email: String,
    @SerializedName("phone_number")
    val phoneNumber: String?,
    val address: String?,
    @SerializedName("role")
    val role: String,
    @SerializedName("department_id")
    val departmentId: Int?,
    @SerializedName("department_name")
    val departmentName: String?
)