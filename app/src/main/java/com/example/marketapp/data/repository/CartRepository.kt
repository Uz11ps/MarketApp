package com.example.marketapp.data.repository

import com.example.marketapp.data.CartItem
import com.example.marketapp.data.CartWithProduct
import com.example.marketapp.data.model.Product
import kotlinx.coroutines.flow.Flow

interface CartRepository {
    fun getCartItems(): Flow<List<CartItem>>
    fun getTotalPrice(): Flow<Double>
    fun getCartItemsCount(): Flow<Int>
    fun getCartWithProducts(): Flow<List<CartWithProduct>>
    suspend fun updateCartItem(cartItem: CartItem)
    suspend fun addToCart(productId: Int, quantity: Int = 1)
    suspend fun addToCart(product: Product, quantity: Int = 1)
    suspend fun removeFromCart(cartItem: CartItem)
    suspend fun clearCart()
    suspend fun isProductInCart(productId: Int): Boolean
    suspend fun getCartItemQuantity(productId: Int): Int
} 