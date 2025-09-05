// In file: domain/repository/AuthRepository.kt

package com.example.id_face_app.domain.repository

import com.example.id_face_app.data.remote.dto.RegisterResponseDto
import com.example.id_face_app.presentation.viewmodels.RegisterFormData

interface AuthRepository {
    suspend fun login(username: String, password: String): String?

    // Sửa lại hàm này
    suspend fun register(
        formData: RegisterFormData,
        imageBytes: ByteArray
    ): RegisterResponseDto?
}
/*
package com.example.id_face_app.domain.repository

import com.example.id_face_app.data.remote.dto.RegisterRequestDto
import com.example.id_face_app.data.remote.dto.RegisterResponseDto

interface AuthRepository {
    suspend fun login(username: String, password: String): String?
    suspend fun register(request: RegisterRequestDto): RegisterResponseDto?
}*/
