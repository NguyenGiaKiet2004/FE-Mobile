package com.example.id_face_app.util

/**
 * Lớp bao bọc (wrapper) chung cho kết quả trả về từ Repository.
 * Dùng để xử lý trạng thái Thành công (Success) hoặc Lỗi (Error).
 * <T> là một kiểu dữ liệu chung, có thể là bất kỳ DTO nào.
 */
sealed class Result<out T> {
    data class Success<out T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
}