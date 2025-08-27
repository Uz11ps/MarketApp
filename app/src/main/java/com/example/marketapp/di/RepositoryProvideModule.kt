package com.example.marketapp.di

import com.example.marketapp.data.api.OrderApiService
import com.example.marketapp.data.repository.ApiOrderRepositoryImpl
import com.example.marketapp.data.repository.OrderRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryProvideModule {

    @Singleton
    @Provides
    @ApiOrder
    fun provideApiOrderRepository(
        orderApiService: OrderApiService
    ): OrderRepository {
        return ApiOrderRepositoryImpl(orderApiService)
    }
} 