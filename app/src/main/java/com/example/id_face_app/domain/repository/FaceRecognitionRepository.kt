package com.example.id_face_app.domain.repository

import com.example.id_face_app.data.remote.dto.VerificationResponseDto
import com.example.id_face_app.util.Result
import okhttp3.MultipartBody

interface FaceRecognitionRepository {
    suspend fun verifyFace(
        token: String,
        userId: String,
        image:  ByteArray // 👉 Thay đổi kiểu dữ liệu thành ByteArray để chứa ảnh khuôn mặt MultipartBody.Part
    ): Result<VerificationResponseDto>
}