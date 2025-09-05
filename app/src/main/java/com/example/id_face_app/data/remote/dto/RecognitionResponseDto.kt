package com.example.id_face_app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class RecognitionResponseDto(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("user")
    val user: UserProfileDto?, // Dùng lại UserProfileDto đã tạo

    @SerializedName("message")
    val message: String
)