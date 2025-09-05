package com.example.id_face_app.di

import com.example.id_face_app.data.remote.ApiService
import com.example.id_face_app.data.repository.AttendanceRepositoryImpl
import com.example.id_face_app.data.repository.AuthRepositoryImpl
import com.example.id_face_app.data.repository.FaceRecognitionRepositoryImpl
import com.example.id_face_app.data.repository.UserRepositoryImpl
import com.example.id_face_app.domain.repository.AttendanceRepository
import com.example.id_face_app.domain.repository.AuthRepository
import com.example.id_face_app.domain.repository.FaceRecognitionRepository
import com.example.id_face_app.domain.repository.UserRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    private const val BASE_URL = "http://172.23.15.71:8000/api/v1/"

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): ApiService {
        return retrofit.create(ApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideAuthRepository(apiService: ApiService): AuthRepository {
        return AuthRepositoryImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideUserRepository(apiService: ApiService): UserRepository {
        return UserRepositoryImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideAttendanceRepository(apiService: ApiService): AttendanceRepository {
        return AttendanceRepositoryImpl(apiService)
    }

    // THÊM HÀM NÀY VÀO CUỐI FILE
    @Provides
    @Singleton
    fun provideFaceRecognitionRepository(apiService: ApiService): FaceRecognitionRepository {
        return FaceRecognitionRepositoryImpl(apiService)
    }
}