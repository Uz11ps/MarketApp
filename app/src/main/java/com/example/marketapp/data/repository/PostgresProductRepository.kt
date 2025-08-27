package com.example.marketapp.data.repository

import android.util.Log
import com.example.marketapp.data.Product
import com.example.marketapp.data.db.PostgresConfig
import com.example.marketapp.data.db.PostgresProductDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Реализация репозитория товаров с использованием PostgreSQL
 */
@Singleton
class PostgresProductRepository @Inject constructor() : ProductRepository {
    
    private val TAG = "PostgresProductRepo"
    private val jdbi = PostgresConfig.getJdbi()
    
    init {
        // Инициализация таблицы и тестовых данных
        try {
            jdbi.onDemand(PostgresProductDao::class.java).let { dao ->
                dao.createTableIfNotExists()
                if (dao.getProductCount() == 0) {
                    dao.populateWithSampleData()
                    Log.d(TAG, "Initialized products table with sample data")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing products database", e)
        }
    }
    
    override fun getAllProducts(): Flow<List<Product>> = flow {
        try {
            val dao = jdbi.onDemand(PostgresProductDao::class.java)
            val products = dao.getAllProducts().map { product ->
                // Конвертируем из модели PostgreSQL в модель Room
                Product(
                    id = product.id,
                    name = product.name,
                    price = product.price,
                    description = product.description,
                    categoryId = product.categoryId,
                    imageUrl = product.imageUrl
                )
            }
            emit(products)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting all products", e)
            emit(emptyList<Product>())
        }
    }.flowOn(Dispatchers.IO)
    
    override suspend fun getProductById(id: Int): Product? = withContext(Dispatchers.IO) {
        try {
            val dao = jdbi.onDemand(PostgresProductDao::class.java)
            val product = dao.getProductById(id)
            product?.let {
                // Конвертируем из модели PostgreSQL в модель Room
                Product(
                    id = it.id,
                    name = it.name,
                    price = it.price,
                    description = it.description,
                    categoryId = it.categoryId,
                    imageUrl = it.imageUrl
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting product by id: $id", e)
            null
        }
    }
    
    override suspend fun insertProduct(product: Product): Long = withContext(Dispatchers.IO) {
        try {
            val dao = jdbi.onDemand(PostgresProductDao::class.java)
            // Конвертируем из модели Room в модель PostgreSQL
            val pgProduct = com.example.marketapp.data.model.Product(
                id = product.id,
                name = product.name,
                price = product.price,
                description = product.description,
                categoryId = product.categoryId,
                imageUrl = product.imageUrl
            )
            dao.insertProductFromObject(pgProduct).toLong()
        } catch (e: Exception) {
            Log.e(TAG, "Error inserting product: $product", e)
            -1L
        }
    }
    
    override suspend fun updateProduct(product: Product): Unit = withContext(Dispatchers.IO) {
        try {
            val dao = jdbi.onDemand(PostgresProductDao::class.java)
            // Конвертируем из модели Room в модель PostgreSQL
            val pgProduct = com.example.marketapp.data.model.Product(
                id = product.id,
                name = product.name,
                price = product.price,
                description = product.description,
                categoryId = product.categoryId, 
                imageUrl = product.imageUrl
            )
            dao.updateProduct(pgProduct)
        } catch (e: Exception) {
            Log.e(TAG, "Error updating product: $product", e)
        }
    }
    
    override suspend fun deleteProduct(product: Product): Unit = withContext(Dispatchers.IO) {
        try {
            val dao = jdbi.onDemand(PostgresProductDao::class.java)
            dao.deleteProduct(product.id)
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting product: $product", e)
        }
    }
    
    override suspend fun getProductsByCategory(categoryId: Int): Flow<List<Product>> = flow {
        try {
            val dao = jdbi.onDemand(PostgresProductDao::class.java)
            val products = dao.getProductsByCategory(categoryId).map { product ->
                // Конвертируем из модели PostgreSQL в модель Room
                Product(
                    id = product.id,
                    name = product.name,
                    price = product.price,
                    description = product.description,
                    categoryId = product.categoryId,
                    imageUrl = product.imageUrl
                )
            }
            emit(products)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting products by category: $categoryId", e)
            emit(emptyList<Product>())
        }
    }.flowOn(Dispatchers.IO)
} 