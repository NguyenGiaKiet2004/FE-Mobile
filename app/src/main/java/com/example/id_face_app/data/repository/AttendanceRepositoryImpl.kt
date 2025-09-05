package com.example.id_face_app.data.repository

import com.example.id_face_app.data.remote.ApiService
import com.example.id_face_app.data.remote.dto.AttendanceRecordDto
import com.example.id_face_app.data.remote.dto.AttendanceResponseDto
import com.example.id_face_app.data.remote.dto.WorkingHoursDto
import com.example.id_face_app.domain.repository.AttendanceRepository
import com.example.id_face_app.util.Result
import javax.inject.Inject
import retrofit2.HttpException // <- THÊM DÒNG NÀY
import java.io.IOException
import java.time.LocalDate

class AttendanceRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : AttendanceRepository {

    override suspend fun checkIn(token: String): Result<AttendanceResponseDto> {
        return try {
            val response = apiService.checkIn("Bearer $token")

            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Check-in thất bại."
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

    override suspend fun checkOut(token: String): Result<AttendanceResponseDto> {
        // Logic cho checkOut tương tự như checkIn, chỉ khác là gọi apiService.checkOut
        return try {
            // Gọi API check-out
            val response = apiService.checkOut("Bearer $token")

            if (response.isSuccessful && response.body() != null) {
                // Trả về kết quả thành công
                Result.Success(response.body()!!)
            } else {
                // Trả về lỗi từ server
                val errorMsg = response.errorBody()?.string() ?: "Check-out thất bại."
                Result.Error(errorMsg)
            }
        }
        // Xử lý lỗi kết nối
        catch (e: IOException) {
            Result.Error("Lỗi kết nối mạng: ${e.message}")
        } catch (e: HttpException) {
            Result.Error("Lỗi HTTP: ${e.code()}")
        } catch (e: Exception) {
            Result.Error("Lỗi không xác định: ${e.message}")
        }
    }

    override suspend fun getAttendanceHistory(
        token: String,
        startDate: String?,
        endDate: String?,
        status: String?
    ): Result<List<AttendanceRecordDto>> {
        return try {
            val response = apiService.getAttendanceHistory(
                "Bearer $token",
                startDate,
                endDate,
                status
            )
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Lấy dữ liệu thất bại."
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

//    override suspend fun getAttendanceHistory(
//        token: String,
//        startDate: LocalDate?,
//        endDate: LocalDate?,
//        status: String?
//    ): List<AttendanceRecordDto> {
//        return try {
//            val response = apiService.getAttendanceHistory(
//                token,
//                startDate?.toString(), // <- CHUYỂN LocalDate THÀNH String
//                endDate?.toString(),   // <- CHUYỂN LocalDate THÀNH String
//                status
//            )
//            if (response.isSuccessful) {
//                response.body() ?: emptyList()
//            } else {
//                emptyList()
//            }
//        } catch (e: Exception) {
//            emptyList()
//        }
//    }

    override suspend fun getDailyWorkingHours(
        token: String,
        startDate: LocalDate?,
        endDate: LocalDate?
    ): WorkingHoursDto? {
        return try {
            val response = apiService.getDailyWorkingHours(
                token,
                startDate?.toString(), // <- CHUYỂN LocalDate THÀNH String
                endDate?.toString()    // <- CHUYỂN LocalDate THÀNH String
            )
            if (response.isSuccessful) {
                response.body()
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun getTodayAttendance(token: String): AttendanceRecordDto? {
        return try {
            val response = apiService.getTodayAttendance(token)
            if (response.isSuccessful) {
                response.body()
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
}
