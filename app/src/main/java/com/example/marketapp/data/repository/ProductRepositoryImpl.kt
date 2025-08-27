package com.example.marketapp.data.repository

import com.example.marketapp.data.Product
import com.example.marketapp.data.ProductDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepositoryImpl @Inject constructor(
    private val productDao: ProductDao
) : ProductRepository {

    override fun getAllProducts(): Flow<List<Product>> = productDao.getAllProducts()

    override suspend fun getProductById(id: Int): Product? = productDao.getProductById(id)

    override suspend fun insertProduct(product: Product): Long = productDao.insert(product)

    override suspend fun updateProduct(product: Product) = productDao.update(product)

    override suspend fun deleteProduct(product: Product) = productDao.delete(product)

    override suspend fun getProductsByCategory(categoryId: Int): Flow<List<Product>> = 
        productDao.getProductsByCategory(categoryId)
} 