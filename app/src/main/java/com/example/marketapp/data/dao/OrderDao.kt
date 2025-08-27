package com.example.marketapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.marketapp.data.Order
import com.example.marketapp.data.OrderItem
import kotlinx.coroutines.flow.Flow

/**
 * Интерфейс для доступа к данным заказов
 */
interface OrderDao {
    
    /**
     * Сохраняет заказ в БД
     */
    suspend fun insertOrder(order: Order): Long
    
    /**
     * Получает список заказов пользователя
     */
    fun getUserOrders(userId: String): Flow<List<Order>>
    
    /**
     * Получает заказ по идентификатору
     */
    suspend fun getOrderById(orderId: String): Order
    
    /**
     * Обновляет статус заказа
     */
    suspend fun updateOrderStatus(orderId: String, status: String)
    
    /**
     * Сохраняет элемент заказа
     */
    suspend fun insertOrderItem(orderItem: OrderItem): Long
    
    /**
     * Сохраняет список элементов заказа
     */
    suspend fun insertOrderItems(orderItems: List<OrderItem>)
    
    /**
     * Получает элементы заказа
     */
    fun getOrderItems(orderId: String): Flow<List<OrderItem>>
    
    /**
     * Получает элементы заказа с информацией о товарах
     */
    fun getOrderItemsWithProductDetails(orderId: String): Flow<List<Map<String, Any>>>
}

@Dao
interface OrderItemDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderItem(orderItem: OrderItem): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderItems(orderItems: List<OrderItem>)
    
    @Query("SELECT * FROM order_items WHERE orderId = :orderId")
    fun getOrderItems(orderId: String): Flow<List<OrderItem>>
    
    @Query("""
        SELECT oi.*, p.name, p.imageUrl 
        FROM order_items oi 
        JOIN products p ON oi.productId = p.id 
        WHERE oi.orderId = :orderId
    """)
    fun getOrderItemsWithProductDetails(orderId: String): Flow<List<Map<String, Any>>>
} 