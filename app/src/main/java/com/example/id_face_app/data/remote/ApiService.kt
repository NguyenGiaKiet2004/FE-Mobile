package com.example.id_face_app.data.remote

import com.example.id_face_app.data.remote.dto.*
import com.google.gson.annotations.SerializedName
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*
import java.time.LocalDate

interface ApiService {
    @FormUrlEncoded
    @POST("auth/token")
    suspend fun login(
        @Field("username") username: String,
        @Field("password") password: String
    ): Response<LoginResponseDto>

    // Sửa lại hàm register trong ApiService.kt
    @Multipart
    @POST("auth/register")
    suspend fun register(
        @Part("employee_id") employeeId: RequestBody,
        @Part("full_name") fullName: RequestBody,
        @Part("email") email: RequestBody,
        @Part("phone_number") phoneNumber: RequestBody,
        @Part("address") address: RequestBody,
        @Part("password") password: RequestBody,
        @Part("password_confirm") passwordConfirm: RequestBody,
        @Part faceImage: MultipartBody.Part // Thêm phần gửi ảnh
    ): Response<RegisterResponseDto>
//    @POST("auth/register")
//    suspend fun register(@Body request: RegisterRequestDto): Response<RegisterResponseDto>

    // Lấy thông tin người dùng
    @GET("me")
    suspend fun getUserProfile(
        @Header("Authorization") token: String
    ): Response<UserProfileDto>

    // Chấm công vào
    @POST("attendance/checkin")
    suspend fun checkIn(
        @Header("Authorization") token: String
    ): Response<AttendanceResponseDto>

    // Chấm công ra
    @POST("attendance/checkout")
    suspend fun checkOut(
        @Header("Authorization") token: String
    ): Response<AttendanceResponseDto>

    // Xác minh khuôn mặt
    @Multipart
    @POST("verify")
    suspend fun verifyFace(
        @Header("Authorization") token: String,
        @Part("user_id_to_verify") userId: RequestBody,
        @Part face_image: MultipartBody.Part
    ): Response<VerificationResponseDto>


    @Multipart
    @POST("recognize")
    suspend fun recognizeFace(
        @Header("Authorization") token: String,
        @Part file: MultipartBody.Part
    ): Response<RecognitionResponseDto>

    // Thêm các hàm này vào
    @GET("attendance/history")
    suspend fun getAttendanceHistory(
        @Header("Authorization") token: String,
        @Query("start_date") startDate: String?, // <- SỬA TỪ LocalDate SANG String
        @Query("end_date") endDate: String?,     // <- SỬA TỪ LocalDate SANG String
        @Query("status_filter") status: String?
    ): Response<List<AttendanceRecordDto>>

    @GET("attendance/working-hours")
    suspend fun getDailyWorkingHours(
        @Header("Authorization") token: String,
        @Query("start_date") startDate: String?, // <- SỬA TỪ LocalDate SANG String
        @Query("end_date") endDate: String?     // <- SỬA TỪ LocalDate SANG String
    ): Response<WorkingHoursDto>

    @GET("attendance/today")
    suspend fun getTodayAttendance( // <- THÊM HÀM NÀY
        @Header("Authorization") token: String
    ): Response<AttendanceRecordDto>

    @PUT("me")
    suspend fun updateUserProfile(
        @Header("Authorization") token: String,
        @Body updatedProfile: UserProfileDto
    ): Response<UserProfileDto> // Thêm hàm này

}