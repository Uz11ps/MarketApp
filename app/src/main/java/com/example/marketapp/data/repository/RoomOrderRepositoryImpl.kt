package com.example.marketapp.data.repository

import com.example.marketapp.data.Order
import com.example.marketapp.data.OrderItem
import com.example.marketapp.data.OrderStatusEnum
import com.example.marketapp.data.dao.OrderDao
import com.example.marketapp.data.model.CartWithProduct
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.flowOf
import java.util.Date
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomOrderRepositoryImpl @Inject constructor(
    private val orderDao: OrderDao
) : OrderRepository {

    override fun getUserOrders(userId: String): Flow<List<com.example.marketapp.data.model.Order>> {
        return orderDao.getUserOrders(userId).map { orders ->
            orders.map { it.toModelOrder() }
        }
    }

    override suspend fun getOrderById(orderId: String): com.example.marketapp.data.model.Order {
        return orderDao.getOrderById(orderId).toModelOrder()
    }

    override suspend fun createOrder(
        userId: String,
        cartItems: List<CartWithProduct>,
        address: String,
        phoneNumber: String
    ): Long {
        val orderId = UUID.randomUUID().toString()
        val totalAmount = cartItems.sumOf { it.cart.quantity * it.product.price }
        val currentDate = Date()
        
        val order = Order(
            id = orderId,
            userId = userId,
            totalAmount = totalAmount,
            status = OrderStatusEnum.PENDING.name,
            orderDate = currentDate,
            address = address,
            phone = phoneNumber
        )
        
        val insertedOrderId = orderDao.insertOrder(order)
        
        val orderItems = cartItems.map { cartWithProduct ->
            OrderItem(
                id = UUID.randomUUID().toString(),
                orderId = orderId,
                productId = cartWithProduct.product.id.toString(),
                quantity = cartWithProduct.cart.quantity,
                price = cartWithProduct.product.price
            )
        }
        
        orderDao.insertOrderItems(orderItems)
        
        return insertedOrderId
    }

    override fun getOrderItems(orderId: String): Flow<List<com.example.marketapp.data.model.OrderItem>> {
        return orderDao.getOrderItems(orderId).map { items ->
            items.map { it.toModelOrderItem() }
        }
    }

    override fun getOrderItemsWithProductDetails(orderId: String): Flow<List<com.example.marketapp.data.model.OrderItem>> {
        return orderDao.getOrderItemsWithProductDetails(orderId).map { items ->
            items.map { map ->
                com.example.marketapp.data.model.OrderItem(
                    id = map["id"] as String,
                    orderId = map["orderId"] as String,
                    productId = map["productId"] as String,
                    quantity = (map["quantity"] as Number).toInt(),
                    price = (map["price"] as Number).toDouble(),
                    productName = map["name"] as? String ?: "Неизвестный товар",
                    productImage = map["imageUrl"] as? String ?: ""
                )
            }
        }
    }

    override suspend fun updateOrderStatus(orderId: String, status: String) {
        orderDao.updateOrderStatus(orderId, status)
    }
    
    // Вспомогательные методы для конвертации между типами
    private fun Order.toModelOrder(): com.example.marketapp.data.model.Order {
        return com.example.marketapp.data.model.Order(
            id = this.id,
            userId = this.userId,
            totalAmount = this.totalAmount,
            status = this.status,
            address = this.address,
            phone = this.phone,
            orderDate = this.createdAt
        )
    }
    
    private fun OrderItem.toModelOrderItem(): com.example.marketapp.data.model.OrderItem {
        return com.example.marketapp.data.model.OrderItem(
            id = this.id,
            orderId = this.orderId,
            productId = this.productId,
            quantity = this.quantity,
            price = this.price
        )
    }
} 