// In file: data/repository/UserRepositoryImpl.kt

package com.example.id_face_app.data.repository

import android.util.Base64
import com.example.id_face_app.data.remote.ApiService
import com.example.id_face_app.data.remote.dto.UserProfileDto
import com.example.id_face_app.domain.repository.UserRepository
import com.example.id_face_app.presentation.viewmodels.RegisterFormData
import com.example.id_face_app.presentation.viewmodels.RegisterResult
import com.example.id_face_app.util.Result
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : UserRepository {

    // ▼▼▼ THAY THẾ TOÀN BỘ HÀM CŨ BẰNG HÀM MỚI NÀY ▼▼▼
    override suspend fun registerUser(formData: RegisterFormData, imageBase64: String): RegisterResult {
        return try {
            // 1. Giải mã chuỗi Base64 của ảnh thành một mảng Byte (ByteArray)
            val imageBytes = Base64.decode(imageBase64, Base64.DEFAULT)

            // 2. Chuyển đổi TẤT CẢ các trường String sang RequestBody
            val employeeIdBody = formData.idStaff.toRequestBody("text/plain".toMediaTypeOrNull())
            val fullNameBody = formData.username.toRequestBody("text/plain".toMediaTypeOrNull())
            val emailBody = formData.email.toRequestBody("text/plain".toMediaTypeOrNull())
            val phoneBody = formData.phone.toRequestBody("text/plain".toMediaTypeOrNull())
            val addressBody = formData.diaChi.toRequestBody("text/plain".toMediaTypeOrNull())
            val passwordBody = formData.password.toRequestBody("text/plain".toMediaTypeOrNull())
            val passwordConfirmBody = formData.confirmPassword.toRequestBody("text/plain".toMediaTypeOrNull())

            // 3. Chuyển đổi mảng byte của ảnh sang MultipartBody.Part
            val imageRequestBody = imageBytes.toRequestBody("image/jpeg".toMediaTypeOrNull())
            val imagePart = MultipartBody.Part.createFormData(
                "faceImage", // Tên key này PHẢI KHỚP với tên key trong backend FastAPI
                "user_face.jpg",
                imageRequestBody
            )

            // 4. Gọi hàm apiService.register với TỪNG tham số đã được chuyển đổi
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

            // 5. Xử lý phản hồi
            if (response.isSuccessful) {
                RegisterResult(true, "Đăng ký thành công!")
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Đăng ký thất bại"
                RegisterResult(false, errorMessage)
            }
        } catch (e: HttpException) {
            e.printStackTrace()
            RegisterResult(false, "Lỗi HTTP: ${e.code()}")
        } catch (e: IOException) {
            e.printStackTrace()
            RegisterResult(false, "Lỗi kết nối mạng: ${e.message}")
        } catch (e: Exception) {
            e.printStackTrace()
            RegisterResult(false, "Lỗi không xác định: ${e.message}")
        }
    }

    override suspend fun getUserProfile(token: String): Result<UserProfileDto> {
        return try {
            val response = apiService.getUserProfile("Bearer $token")
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Lấy thông tin thất bại."
                Result.Error(errorMsg)
            }
        } catch (e: HttpException) {
            Result.Error("Lỗi HTTP: ${e.code()}")
        } catch (e: IOException) {
            Result.Error("Lỗi kết nối mạng: ${e.message}")
        } catch (e: Exception) {
            Result.Error("Lỗi không xác định: ${e.message}")
        }
    }

    override suspend fun updateUserProfile(token: String, userProfile: UserProfileDto): Result<UserProfileDto> {
        return try {
            val response = apiService.updateUserProfile("Bearer $token", userProfile)
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Cập nhật thất bại."
                Result.Error(errorMsg)
            }
        } catch (e: HttpException) {
            Result.Error("Lỗi HTTP: ${e.code()}")
        } catch (e: IOException) {
            Result.Error("Lỗi kết nối mạng: ${e.message}")
        } catch (e: Exception) {
            Result.Error("Lỗi không xác định: ${e.message}")
        }
    }
}
/*
package com.example.id_face_app.data.repository

import com.example.id_face_app.data.remote.ApiService
import com.example.id_face_app.data.remote.dto.RegisterRequestDto
import com.example.id_face_app.data.remote.dto.UserProfileDto
import com.example.id_face_app.domain.repository.UserRepository
import com.example.id_face_app.presentation.viewmodels.RegisterFormData
import com.example.id_face_app.presentation.viewmodels.RegisterResult
import com.example.id_face_app.util.Result
import javax.inject.Inject
import java.io.IOException
import retrofit2.HttpException // <- THÊM DÒNG NÀY

class UserRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : UserRepository {
    override suspend fun registerUser(formData: RegisterFormData, imageBase64: String): RegisterResult {
        return try {
            val request = RegisterRequestDto(
                employeeId = formData.idStaff,
                fullName = formData.username,
                email = formData.email,
                phoneNumber = formData.phone,
                password = formData.password,
                address = formData.diaChi,
                passwordConfirm = formData.confirmPassword
            )
            val response = apiService.register(request)
            if (response.isSuccessful) {
                // ... xử lý phản hồi ...
                RegisterResult(true, "Đăng ký thành công!")
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Đăng ký thất bại."
                RegisterResult(false, errorMessage)
            }
        } catch (e: HttpException) {
            e.printStackTrace()
            RegisterResult(false, "Lỗi HTTP: ${e.code()}")
        } catch (e: IOException) {
            e.printStackTrace()
            RegisterResult(false, "Lỗi kết nối mạng: ${e.message}")
        } catch (e: Exception) {
            e.printStackTrace()
            RegisterResult(false, "Lỗi không xác định: ${e.message}")
        }
    }

    override suspend fun getUserProfile(token: String): Result<UserProfileDto> {
        return try {
            val response = apiService.getUserProfile("Bearer $token")
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Lấy thông tin thất bại."
                Result.Error(errorMsg)
            }
        } catch (e: HttpException) {
            Result.Error("Lỗi HTTP: ${e.code()}")
        } catch (e: IOException) {
            Result.Error("Lỗi kết nối mạng: ${e.message}")
        } catch (e: Exception) {
            Result.Error("Lỗi không xác định: ${e.message}")
        }
    }

    override suspend fun updateUserProfile(token: String, userProfile: UserProfileDto): Result<UserProfileDto> {
        return try {
            val response = apiService.updateUserProfile("Bearer $token", userProfile)
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Cập nhật thất bại."
                Result.Error(errorMsg)
            }
        } catch (e: HttpException) {
            Result.Error("Lỗi HTTP: ${e.code()}")
        } catch (e: IOException) {
            Result.Error("Lỗi kết nối mạng: ${e.message}")
        } catch (e: Exception) {
            Result.Error("Lỗi không xác định: ${e.message}")
        }
    }
}
*/
