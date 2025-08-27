package com.example.marketapp.data.repository

import com.example.marketapp.data.OrderStatusEnum
import com.example.marketapp.data.model.CartWithProduct
import com.example.marketapp.data.model.Order
import com.example.marketapp.data.model.OrderItem
import com.example.marketapp.data.api.OrderApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.Date
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Реализация OrderRepository использующая REST API
 */
@Singleton
class ApiOrderRepositoryImpl @Inject constructor(
    private val orderApiService: OrderApiService
) : OrderRepository {

    override fun getUserOrders(userId: String): Flow<List<Order>> = flow {
        try {
            val response = orderApiService.getUserOrders(userId)
            emit(response)
        } catch (e: Exception) {
            emit(emptyList())
        }
    }

    override suspend fun getOrderById(orderId: String): Order {
        return orderApiService.getOrderById(orderId)
    }

    override suspend fun createOrder(
        userId: String,
        cartItems: List<CartWithProduct>,
        address: String,
        phoneNumber: String
    ): Long {
        val orderId = UUID.randomUUID().toString()
        val totalAmount = cartItems.sumOf { it.cart.quantity * it.product.price }
        val currentTime = System.currentTimeMillis()
        
        val order = Order(
            id = orderId,
            userId = userId,
            totalAmount = totalAmount,
            status = OrderStatusEnum.PENDING.name,
            address = address,
            phone = phoneNumber,
            orderDate = Date(currentTime)
        )
        
        val orderItems = cartItems.map { cartWithProduct ->
            OrderItem(
                id = UUID.randomUUID().toString(),
                orderId = orderId,
                productId = cartWithProduct.product.id.toString(),
                quantity = cartWithProduct.cart.quantity,
                price = cartWithProduct.product.price,
                productName = cartWithProduct.product.name,
                productImage = cartWithProduct.product.imageUrl
            )
        }
        
        try {
            orderApiService.createOrder(order)
            orderApiService.createOrderItems(orderItems)
        } catch (e: Exception) {
            throw e
        }
        
        return orderId.hashCode().toLong()
    }

    override fun getOrderItems(orderId: String): Flow<List<OrderItem>> = flow {
        try {
            val response = orderApiService.getOrderItems(orderId)
            emit(response)
        } catch (e: Exception) {
            emit(emptyList())
        }
    }

    override fun getOrderItemsWithProductDetails(orderId: String): Flow<List<OrderItem>> = flow {
        try {
            val response = orderApiService.getOrderItems(orderId)
            emit(response)
        } catch (e: Exception) {
            emit(emptyList())
        }
    }

    override suspend fun updateOrderStatus(orderId: String, status: String) {
        orderApiService.updateOrderStatus(orderId, status)
    }
} 