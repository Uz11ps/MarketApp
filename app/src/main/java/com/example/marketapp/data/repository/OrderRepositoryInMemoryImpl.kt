package com.example.marketapp.data.repository

import com.example.marketapp.data.model.CartWithProduct
import com.example.marketapp.data.OrderStatusEnum
import com.example.marketapp.data.model.Order
import com.example.marketapp.data.model.OrderItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.util.Date
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderRepositoryInMemoryImpl @Inject constructor() : OrderRepository {
    
    private val orders = MutableStateFlow<List<Order>>(emptyList())
    private val orderItems = MutableStateFlow<List<OrderItem>>(emptyList())
    
    override fun getUserOrders(userId: String): Flow<List<Order>> {
        return orders.map { list -> list.filter { it.userId == userId } }
    }
    
    override suspend fun getOrderById(orderId: String): Order {
        return orders.value.find { it.id == orderId }
            ?: throw IllegalArgumentException("Order not found")
    }
    
    override suspend fun createOrder(userId: String, cartItems: List<CartWithProduct>, address: String, phoneNumber: String): Long {
        val totalAmount = cartItems.sumOf { it.cart.quantity * it.product.price }
        
        val orderId = UUID.randomUUID().toString()
        
        val order = Order(
            id = orderId,
            userId = userId,
            totalAmount = totalAmount,
            status = OrderStatusEnum.PENDING.name,
            orderDate = Date(),
            address = address,
            phone = phoneNumber
        )
        
        orders.value = orders.value + order
        
        val items = cartItems.map { cartItem ->
            OrderItem(
                id = UUID.randomUUID().toString(),
                orderId = orderId,
                productId = cartItem.product.id.toString(),
                quantity = cartItem.cart.quantity,
                price = cartItem.product.price
            )
        }
        
        orderItems.value = orderItems.value + items
        
        return orderId.hashCode().toLong()
    }
    
    override fun getOrderItems(orderId: String): Flow<List<OrderItem>> {
        return orderItems.map { list -> list.filter { it.orderId == orderId } }
    }
    
    override fun getOrderItemsWithProductDetails(orderId: String): Flow<List<OrderItem>> {
        return orderItems.map { list -> list.filter { it.orderId == orderId } }
    }
    
    override suspend fun updateOrderStatus(orderId: String, status: String) {
        val ordersList = orders.value.toMutableList()
        val orderIndex = ordersList.indexOfFirst { it.id == orderId }
        
        if (orderIndex >= 0) {
            val order = ordersList[orderIndex]
            order.status = status
            ordersList[orderIndex] = order
            orders.value = ordersList
        }
    }
} 