// HÃY SỬA LẠI THÀNH NHƯ SAU
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false      // Sửa dòng này
    alias(libs.plugins.hilt.android) apply false
}