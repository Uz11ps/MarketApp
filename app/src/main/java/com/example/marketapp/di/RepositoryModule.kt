package com.example.marketapp.di

import com.example.marketapp.data.api.OrderApiService
import com.example.marketapp.data.repository.ApiOrderRepositoryImpl
import com.example.marketapp.data.repository.CartRepository
import com.example.marketapp.data.repository.CartRepositoryImpl
import com.example.marketapp.data.repository.OrderRepository
import com.example.marketapp.data.repository.OrderRepositoryImpl
import com.example.marketapp.data.repository.OrderRepositoryInMemoryImpl
import com.example.marketapp.data.repository.ProductRepository
import com.example.marketapp.data.repository.ProductRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
annotation class FirebaseOrder

@Qualifier
annotation class DatabaseOrder

@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class ApiOrder

@Qualifier
annotation class InMemoryOrder

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryBindModule {

    @Binds
    @Singleton
    abstract fun bindProductRepository(impl: ProductRepositoryImpl): ProductRepository

    @Binds
    @Singleton
    abstract fun bindCartRepository(impl: CartRepositoryImpl): CartRepository

    @Binds
    @Singleton
    @FirebaseOrder
    abstract fun bindFirebaseOrderRepository(impl: OrderRepositoryImpl): OrderRepository

    @Binds
    @Singleton
    @InMemoryOrder
    abstract fun bindInMemoryOrderRepository(impl: OrderRepositoryInMemoryImpl): OrderRepository
}