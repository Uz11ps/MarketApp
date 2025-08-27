package com.example.marketapp.di

import android.content.Context
import com.example.marketapp.data.api.ApiService
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ApiModule {

    private const val BASE_URL = "https://api.example.com/api/" // Замените на реальный URL вашего API

    @Provides
    @Singleton
    fun provideHttpLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(loggingInterceptor: HttpLoggingInterceptor): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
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
    fun provideFirebaseFirestore(@ApplicationContext context: Context): FirebaseFirestore {
        try {
            return FirebaseFirestore.getInstance()
        } catch (e: IllegalStateException) {
            // Если Firebase не инициализирован, попробуем инициализировать его
            val firebaseApp = FirebaseApp.initializeApp(context)
            return if (firebaseApp != null) {
                FirebaseFirestore.getInstance(firebaseApp)
            } else {
                throw IllegalStateException("Не удалось инициализировать Firebase")
            }
        }
    }
    
    @Provides
    @Singleton
    fun provideFirebaseAuth(@ApplicationContext context: Context): FirebaseAuth {
        try {
            return FirebaseAuth.getInstance()
        } catch (e: IllegalStateException) {
            // Если Firebase не инициализирован, попробуем инициализировать его
            val firebaseApp = FirebaseApp.initializeApp(context)
            return if (firebaseApp != null) {
                FirebaseAuth.getInstance(firebaseApp)
            } else {
                throw IllegalStateException("Не удалось инициализировать FirebaseAuth")
            }
        }
    }
} 