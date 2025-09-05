// In file: data/repository/AuthRepositoryImpl.kt

package com.example.id_face_app.data.repository

import com.example.id_face_app.data.remote.ApiService
import com.example.id_face_app.data.remote.dto.RegisterResponseDto
import com.example.id_face_app.domain.repository.AuthRepository
import com.example.id_face_app.presentation.viewmodels.RegisterFormData
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : AuthRepository {
    override suspend fun login(username: String, password: String): String? {
        // ... hàm login giữ nguyên
        return try {
            val response = apiService.login(username, password)
            if (response.isSuccessful) {
                response.body()?.accessToken
            } else {
                "Login error: ${response.code()}"
            }
        } catch (e: Exception) {
            "Network error: ${e.message}"
        }
    }

    // ▼▼▼ VIẾT LẠI HOÀN TOÀN HÀM NÀY ▼▼▼
    override suspend fun register(
        formData: RegisterFormData,
        imageBytes: ByteArray
    ): RegisterResponseDto? {
        return try {
            // 1. Chuyển đổi tất cả các trường String sang RequestBody
            val employeeIdBody = formData.idStaff.toRequestBody("text/plain".toMediaTypeOrNull())
            val fullNameBody = formData.username.toRequestBody("text/plain".toMediaTypeOrNull())
            val emailBody = formData.email.toRequestBody("text/plain".toMediaTypeOrNull())
            val phoneBody = formData.phone.toRequestBody("text/plain".toMediaTypeOrNull())
            val addressBody = formData.diaChi.toRequestBody("text/plain".toMediaTypeOrNull())
            val passwordBody = formData.password.toRequestBody("text/plain".toMediaTypeOrNull())
            val passwordConfirmBody = formData.confirmPassword.toRequestBody("text/plain".toMediaTypeOrNull())

            // 2. Chuyển đổi mảng byte của ảnh sang MultipartBody.Part
            val imageRequestBody = imageBytes.toRequestBody("image/jpeg".toMediaTypeOrNull())
            val imagePart = MultipartBody.Part.createFormData(
                "face_image", // Tên key này phải khớp với tên key trong backend FastAPI
                "user_face.jpg",
                imageRequestBody
            )

            // 3. Gọi ApiService với các tham số đã được chuyển đổi
            val response = apiService.register(
                employeeId = employeeIdBody,
                fullName = fullNameBody,
                email = emailBody,
                phoneNumber = phoneBody,
                address = addressBody,
                password = passwordBody,
                passwordConfirm = passwordConfirmBody,
                faceImage = imagePart // Gửi ảnh đi
            )

            if (response.isSuccessful) {
                response.body()
            } else {
                // Có thể log lỗi chi tiết hơn ở đây
                // Log.e("AuthRepo", "Register failed: ${response.errorBody()?.string()}")
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
/*
package com.example.id_face_app.data.repository

import com.example.id_face_app.data.remote.ApiService
import com.example.id_face_app.data.remote.dto.RegisterRequestDto
import com.example.id_face_app.data.remote.dto.RegisterResponseDto
import com.example.id_face_app.domain.repository.AuthRepository
import com.example.id_face_app.domain.repository.UserRepository
import com.example.id_face_app.presentation.viewmodels.RegisterFormData
import com.example.id_face_app.presentation.viewmodels.RegisterResult
import javax.inject.Inject
import retrofit2.HttpException
import java.io.IOException

class AuthRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : AuthRepository {
    override suspend fun login(username: String, password: String): String? {
        return try {
            val response = apiService.login(username, password)
            if (response.isSuccessful) {
                response.body()?.accessToken
            } else {
                "Login error: ${response.code()}"
            }
        } catch (e: Exception) {
            "Network error: ${e.message}"
        }
    }

    override suspend fun register(request: RegisterRequestDto): RegisterResponseDto? {
        return try {
            val response = apiService.register(request)
            if (response.isSuccessful) {
                response.body()
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}*/
