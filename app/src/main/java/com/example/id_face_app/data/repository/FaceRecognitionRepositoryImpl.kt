package com.example.id_face_app.data.repository

import android.util.Log
import com.example.id_face_app.data.remote.ApiService
import com.example.id_face_app.data.remote.dto.VerificationResponseDto
import com.example.id_face_app.domain.repository.FaceRecognitionRepository
import com.example.id_face_app.util.Result
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class FaceRecognitionRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : FaceRecognitionRepository {

    override suspend fun verifyFace(
        token: String,
        userId: String,
        imageBytes: ByteArray
    ): Result<VerificationResponseDto> {
        return try {
            // Tạo RequestBody từ ByteArray (JPEG)
            val requestBody = imageBytes.toRequestBody("image/jpeg".toMediaTypeOrNull())
            val imagePart = MultipartBody.Part.createFormData(
                "face_image", // 👈 phải đúng key server yêu cầu
                "photo.jpg",
                requestBody
            )

            val userIdBody = userId.toRequestBody("text/plain".toMediaTypeOrNull())

            // Gọi API
            val response = apiService.verifyFace("Bearer $token", userIdBody, imagePart)

            if (response.isSuccessful && response.body() != null) {
                val responseBody = response.body()!!
                Log.d("FaceRecognition", "API Response: success=${responseBody.success}, message=${responseBody.message}")
                Result.Success(responseBody)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Xác minh khuôn mặt thất bại."
                Log.e("FaceRecognition", "API Error: $errorMsg")
                Result.Error(errorMsg)
            }
        } catch (e: IOException) {
            Result.Error("Lỗi kết nối mạng: ${e.message}")
        } catch (e: HttpException) {
            Result.Error("Lỗi HTTP: ${e.code()}")
        } catch (e: Exception) {
            Result.Error("Lỗi không xác định: ${e.message}")
        }
    }


    /*override suspend fun verifyFace(
        token: String,
        userId: String,
        image: MultipartBody.Part
    ): Result<VerificationResponseDto> {
        return try {
            val userIdBody = userId.toRequestBody("text/plain".toMediaTypeOrNull())
            val response = apiService.verifyFace("Bearer $token", userIdBody, image)

            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Xác minh khuôn mặt thất bại."
                Result.Error(errorMsg)
            }
        } catch (e: IOException) {
            Result.Error("Lỗi kết nối mạng: ${e.message}")
        } catch (e: HttpException) {
            Result.Error("Lỗi HTTP: ${e.code()}")
        } catch (e: Exception) {
            Result.Error("Lỗi không xác định: ${e.message}")
        }
    }*/
}