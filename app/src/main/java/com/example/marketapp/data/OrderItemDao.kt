package com.example.marketapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Dao
interface OrderItemDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderItem(item: OrderItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderItems(list: List<OrderItem>)

    @Query("SELECT * FROM orderItems WHERE orderId = :orderId")
    fun getOrderItems(orderId: String): Flow<List<OrderItem>>

    /**
     * Получает список элементов заказа с информацией о продуктах
     * 
     * @param orderId ID заказа
     * @return Flow со списком элементов заказа
     */
    @Query("SELECT * FROM orderItems WHERE orderId = :orderId")
    fun getOrderItemsWithProductDetails(orderId: String): Flow<List<OrderItem>>
}
