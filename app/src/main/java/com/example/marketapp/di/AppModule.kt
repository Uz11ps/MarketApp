package com.example.marketapp.di

import android.content.Context
import com.example.marketapp.data.AppDatabase
import com.example.marketapp.data.CartDao
import com.example.marketapp.data.CategoryDao
import com.example.marketapp.data.OrderDao
import com.example.marketapp.data.ProductDao
import com.example.marketapp.data.UserDao
import com.example.marketapp.data.dao.OrderDaoAdapter
import com.example.marketapp.data.repository.AuthRepository
import com.example.marketapp.data.repository.AuthRepositoryImpl
import com.google.firebase.auth.FirebaseAuth
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    fun provideProductDao(database: AppDatabase): ProductDao {
        return database.productDao()
    }

    @Provides
    fun provideCategoryDao(database: AppDatabase): CategoryDao {
        return database.categoryDao()
    }

    @Provides
    fun provideCartDao(database: AppDatabase): CartDao {
        return database.cartDao()
    }

    @Provides
    fun provideOrderDao(database: AppDatabase): OrderDao {
        return database.orderDao()
    }

    @Provides
    fun provideUserDao(database: AppDatabase): UserDao {
        return database.userDao()
    }

    @Provides
    @Singleton
    fun provideOrderDaoAdapter(orderDao: OrderDao): com.example.marketapp.data.dao.OrderDao {
        return OrderDaoAdapter(orderDao)
    }

    @Provides
    @Singleton
    fun provideAuthRepository(
        @ApplicationContext context: Context,
        userDao: UserDao,
        firebaseAuth: FirebaseAuth
    ): AuthRepository {
        return AuthRepositoryImpl(context, userDao, firebaseAuth)
    }
} 