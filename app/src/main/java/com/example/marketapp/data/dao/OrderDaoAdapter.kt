package com.example.marketapp.data.dao

import com.example.marketapp.data.Order
import com.example.marketapp.data.OrderDao
import com.example.marketapp.data.OrderItem
import com.example.marketapp.data.OrderStatusEnum
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Адаптер для OrderDao, реализующий интерфейс в модуле data.dao
 */
@Singleton
class OrderDaoAdapter @Inject constructor(
    private val orderDao: OrderDao
) : com.example.marketapp.data.dao.OrderDao {
    
    // Временное хранилище для OrderItems (в реальном приложении должно быть в базе данных)
    private val orderItems = mutableMapOf<String, MutableList<OrderItem>>()
    
    override suspend fun insertOrder(order: Order): Long {
        return orderDao.insertOrder(order)
    }
    
    override fun getUserOrders(userId: String): Flow<List<Order>> {
        return orderDao.getUserOrders(userId)
    }
    
    override suspend fun getOrderById(orderId: String): Order {
        return orderDao.getOrderById(orderId)
    }
    
    override suspend fun updateOrderStatus(orderId: String, status: String) {
        orderDao.updateOrderStatus(orderId, status)
    }
    
    override suspend fun insertOrderItem(orderItem: OrderItem): Long {
        val items = orderItems.getOrPut(orderItem.orderId) { mutableListOf() }
        items.add(orderItem)
        return 1L // Имитация успешной вставки
    }
    
    override suspend fun insertOrderItems(orderItems: List<OrderItem>) {
        for (item in orderItems) {
            insertOrderItem(item)
        }
    }
    
    override fun getOrderItems(orderId: String): Flow<List<OrderItem>> {
        return flowOf(orderItems[orderId] ?: emptyList())
    }
    
    override fun getOrderItemsWithProductDetails(orderId: String): Flow<List<Map<String, Any>>> {
        val items = orderItems[orderId] ?: emptyList()
        return flowOf(items.map { item ->
            mapOf(
                "id" to item.id,
                "orderId" to item.orderId,
                "productId" to item.productId,
                "quantity" to item.quantity,
                "price" to item.price,
                "name" to (item.productName ?: "Неизвестный товар"),
                "imageUrl" to (item.productImage ?: "")
            )
        })
    }
}

/**
 * Адаптер для совместимости между разными версиями OrderItemDao
 * Проксирует вызовы к OrderItemDao на типы из пакета model
 */
@Singleton
class OrderItemDaoAdapter @Inject constructor(
    private val orderItemDao: com.example.marketapp.data.dao.OrderItemDao
) : OrderItemDao {
    
    override suspend fun insertOrderItem(orderItem: OrderItem): Long {
        return orderItemDao.insertOrderItem(orderItem)
    }
    
    override suspend fun insertOrderItems(orderItems: List<OrderItem>) {
        orderItemDao.insertOrderItems(orderItems)
    }
    
    override fun getOrderItems(orderId: String): Flow<List<OrderItem>> {
        return orderItemDao.getOrderItems(orderId)
    }
    
    override fun getOrderItemsWithProductDetails(orderId: String): Flow<List<Map<String, Any>>> {
        return orderItemDao.getOrderItemsWithProductDetails(orderId)
    }
} 