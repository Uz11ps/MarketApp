package com.example.marketapp.data.repository

import com.example.marketapp.data.model.CartWithProduct
import com.example.marketapp.data.model.Order
import com.example.marketapp.data.model.OrderItem
import kotlinx.coroutines.flow.Flow

/**
 * Интерфейс для работы с заказами
 */
interface OrderRepository {
    /**
     * Получает список заказов пользователя
     */
    fun getUserOrders(userId: String): Flow<List<Order>>
    
    /**
     * Получает заказ по его ID
     */
    suspend fun getOrderById(orderId: String): Order
    
    /**
     * Создает новый заказ
     */
    suspend fun createOrder(
        userId: String,
        cartItems: List<CartWithProduct>,
        address: String = "",
        phoneNumber: String = ""
    ): Long
    
    /**
     * Получает список элементов заказа
     */
    fun getOrderItems(orderId: String): Flow<List<OrderItem>>
    
    /**
     * Получает список элементов заказа с информацией о продуктах
     */
    fun getOrderItemsWithProductDetails(orderId: String): Flow<List<OrderItem>>
    
    /**
     * Обновляет статус заказа
     */
    suspend fun updateOrderStatus(orderId: String, status: String)
}