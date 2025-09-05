package com.example.id_face_app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class LoginResponseDto(
    @SerializedName("access_token")
    val accessToken: String,
    @SerializedName("token_type")
    val tokenType: String
)

data class RegisterResponseDto(
    @SerializedName("user_id")
    val userId: Int,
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

data class RegisterRequestDto(
    @SerializedName("employee_id")
    val employeeId: String,
    @SerializedName("full_name")
    val fullName: String,
    val email: String,
    @SerializedName("phone_number")
    val phoneNumber: String?,
    val address: String?,
    val password: String,
    @SerializedName("password_confirm")
    val passwordConfirm: String
)

//data class UserProfileDto(
//    @SerializedName("user_id")
//    val userId: Int,
//    @SerializedName("employee_id")
//    val employeeId: String,
//    @SerializedName("full_name")
//    val fullName: String,
//    val email: String,
//    @SerializedName("phone_number")
//    val phoneNumber: String?,
//    val address: String?,
//    @SerializedName("role")
//    val role: String,
//    @SerializedName("department_id")
//    val departmentId: Int?,
//    @SerializedName("department_name")
//    val departmentName: String?
//)