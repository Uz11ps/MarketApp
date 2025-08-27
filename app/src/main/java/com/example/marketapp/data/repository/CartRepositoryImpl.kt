package com.example.marketapp.data.repository

import com.example.marketapp.data.CartItem
import com.example.marketapp.data.CartDao
import com.example.marketapp.data.CartWithProduct
import com.example.marketapp.data.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CartRepositoryImpl @Inject constructor(
    private val cartDao: CartDao
) : CartRepository {

    override fun getCartItems(): Flow<List<CartItem>> {
        return cartDao.getAllCartItems()
    }

    override fun getTotalPrice(): Flow<Double> {
        return cartDao.getCartWithProducts().map { cartItems ->
            cartItems.sumOf { it.price * it.quantity }
        }
    }

    override fun getCartItemsCount(): Flow<Int> {
        return cartDao.getCartItemsCount()
    }

    override suspend fun updateCartItem(cartItem: CartItem) {
        cartDao.update(cartItem)
    }

    override suspend fun addToCart(productId: Int, quantity: Int) {
        val existingCart = cartDao.getCartItemByProductId(productId)
        if (existingCart != null) {
            cartDao.update(existingCart.copy(quantity = existingCart.quantity + quantity))
        } else {
            cartDao.insert(CartItem(productId = productId, quantity = quantity))
        }
    }

    override suspend fun removeFromCart(cartItem: CartItem) {
        cartDao.delete(cartItem)
    }

    override suspend fun clearCart() {
        cartDao.deleteAll()
    }

    override suspend fun isProductInCart(productId: Int): Boolean {
        return cartDao.getCartItemByProductId(productId) != null
    }

    override suspend fun getCartItemQuantity(productId: Int): Int {
        val cartItem = cartDao.getCartItemByProductId(productId)
        return cartItem?.quantity ?: 0
    }

    override fun getCartWithProducts(): Flow<List<CartWithProduct>> {
        return cartDao.getCartWithProducts()
    }

    override suspend fun addToCart(product: com.example.marketapp.data.model.Product, quantity: Int) {
        addToCart(product.id, quantity)
    }
} 