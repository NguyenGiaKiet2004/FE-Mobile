package com.example.id_face_app.domain.repository

import android.net.http.HttpException
import com.example.id_face_app.data.remote.ApiService
import com.example.id_face_app.data.remote.dto.UserProfileDto
import com.example.id_face_app.presentation.viewmodels.RegisterFormData
import com.example.id_face_app.presentation.viewmodels.RegisterResult
import com.example.id_face_app.util.Result
import java.io.IOException
import javax.inject.Inject

interface UserRepository {
    suspend fun registerUser(formData: RegisterFormData, imageBase64: String): RegisterResult
    // Thêm hàm mới
    suspend fun getUserProfile(token: String): Result<UserProfileDto>
    suspend fun updateUserProfile(token: String, userProfile: UserProfileDto): Result<UserProfileDto> // Thêm hàm này
}

