package com.example.marketapp.di

import com.example.marketapp.data.db.PostgresConfig
import com.example.marketapp.data.db.PostgresCategoryDao
import com.example.marketapp.data.db.PostgresProductDao
import com.example.marketapp.data.repository.PostgresProductRepository
import com.example.marketapp.data.repository.ProductRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import org.jdbi.v3.core.Jdbi
import javax.inject.Qualifier
import javax.inject.Singleton

/**
 * Квалификатор для репозитория PostgreSQL
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class PostgresRepo

/**
 * Модуль Hilt для работы с PostgreSQL
 */
@Module
@InstallIn(SingletonComponent::class)
object PostgresModule {
    
    @Provides
    @Singleton
    fun provideJdbi(): Jdbi {
        return PostgresConfig.getJdbi()
    }
    
    @Provides
    @Singleton
    fun providePostgresProductDao(jdbi: Jdbi): PostgresProductDao {
        return jdbi.onDemand(PostgresProductDao::class.java)
    }
    
    @Provides
    @Singleton
    fun providePostgresCategoryDao(jdbi: Jdbi): PostgresCategoryDao {
        return jdbi.onDemand(PostgresCategoryDao::class.java)
    }
    
    @Provides
    @Singleton
    @PostgresRepo
    fun providePostgresProductRepository(postgresProductRepository: PostgresProductRepository): ProductRepository {
        return postgresProductRepository
    }
} 