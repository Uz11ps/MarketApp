package com.example.marketapp.data.repository

import com.example.marketapp.data.model.Product
import com.example.marketapp.data.api.ApiService
import com.example.marketapp.data.api.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteProductRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun getProducts(): Flow<Resource<List<Product>>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.getProducts()
            if (response.isSuccessful) {
                response.body()?.let {
                    emit(Resource.Success(it))
                } ?: emit(Resource.Error("Пустой ответ от сервера"))
            } else {
                emit(Resource.Error("Ошибка: ${response.code()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error("Сетевая ошибка: ${e.message}"))
        }
    }

    suspend fun getProductById(id: Int): Flow<Resource<Product>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.getProductById(id)
            if (response.isSuccessful) {
                response.body()?.let {
                    emit(Resource.Success(it))
                } ?: emit(Resource.Error("Пустой ответ от сервера"))
            } else {
                emit(Resource.Error("Ошибка: ${response.code()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error("Сетевая ошибка: ${e.message}"))
        }
    }

    suspend fun createProduct(product: Product): Flow<Resource<Product>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.createProduct(product)
            if (response.isSuccessful) {
                response.body()?.let {
                    emit(Resource.Success(it))
                } ?: emit(Resource.Error("Пустой ответ от сервера"))
            } else {
                emit(Resource.Error("Ошибка: ${response.code()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error("Сетевая ошибка: ${e.message}"))
        }
    }

    suspend fun updateProduct(product: Product): Flow<Resource<Product>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.updateProduct(product.id, product)
            if (response.isSuccessful) {
                response.body()?.let {
                    emit(Resource.Success(it))
                } ?: emit(Resource.Error("Пустой ответ от сервера"))
            } else {
                emit(Resource.Error("Ошибка: ${response.code()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error("Сетевая ошибка: ${e.message}"))
        }
    }

    suspend fun deleteProduct(productId: Int): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.deleteProduct(productId)
            if (response.isSuccessful) {
                emit(Resource.Success(Unit))
            } else {
                emit(Resource.Error("Ошибка: ${response.code()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error("Сетевая ошибка: ${e.message}"))
        }
    }
} 