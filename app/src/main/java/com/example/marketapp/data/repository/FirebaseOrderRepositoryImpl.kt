package com.example.marketapp.data.repository

import com.example.marketapp.data.OrderStatusEnum
import com.example.marketapp.data.model.CartWithProduct
import com.example.marketapp.data.model.Order
import com.example.marketapp.data.model.OrderItem
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import java.util.Date
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseOrderRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : OrderRepository {
    
    private val ordersCollection = firestore.collection("orders")
    private val orderItemsCollection = firestore.collection("orderItems")
    
    override fun getUserOrders(userId: String): Flow<List<Order>> = flow {
        val orders = getUserOrdersInternal(userId)
        emit(orders)
    }
    
    override suspend fun getOrderById(orderId: String): Order {
        return try {
            val document = ordersCollection.document(orderId).get().await()
            document.toObject(Order::class.java)?.apply {
                id = document.id
            } ?: throw IllegalArgumentException("Заказ не найден")
        } catch (e: Exception) {
            throw e
        }
    }
    
    override suspend fun createOrder(
        userId: String,
        cartItems: List<CartWithProduct>,
        address: String,
        phoneNumber: String
    ): Long {
        try {
            val orderId = UUID.randomUUID().toString()
            val totalAmount = cartItems.sumOf { it.cart.quantity * it.product.price }
            
            val order = Order(
                id = orderId,
                userId = userId,
                totalAmount = totalAmount,
                status = OrderStatusEnum.PENDING.name,
                orderDate = Date(),
                address = address,
                phone = phoneNumber
            )
            
            ordersCollection.document(orderId).set(order).await()
            
            for (cartItem in cartItems) {
                val orderItemId = UUID.randomUUID().toString()
                val orderItem = OrderItem(
                    id = orderItemId,
                    orderId = orderId,
                    productId = cartItem.product.id.toString(),
                    quantity = cartItem.cart.quantity,
                    price = cartItem.product.price
                )
                orderItemsCollection.document(orderItemId).set(orderItem).await()
            }
            
            return orderId.hashCode().toLong()
        } catch (e: Exception) {
            throw e
        }
    }
    
    override fun getOrderItems(orderId: String): Flow<List<OrderItem>> = flow {
        val items = getOrderItemsByOrderIdInternal(orderId)
        emit(items)
    }
    
    override fun getOrderItemsWithProductDetails(orderId: String): Flow<List<OrderItem>> = flow {
        val items = getOrderItemsByOrderIdInternal(orderId)
        val itemsWithDetails = items.map { item ->
            item.copy(
                id = item.id,
                orderId = item.orderId,
                productId = item.productId,
                quantity = item.quantity,
                price = item.price,
                productName = "Товар #${item.productId}",
                productImage = "https://picsum.photos/id/${item.productId}/200"
            )
        }
        emit(itemsWithDetails)
    }
    
    override suspend fun updateOrderStatus(orderId: String, status: String) {
        ordersCollection.document(orderId)
            .update("status", status)
            .await()
    }
    
    private suspend fun getUserOrdersInternal(userId: String): List<Order> {
        return try {
            val snapshot = ordersCollection
                .whereEqualTo("userId", userId)
                .get()
                .await()
            
            snapshot.documents.mapNotNull { document ->
                document.toObject(Order::class.java)?.apply {
                    id = document.id
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    private suspend fun getOrderItemsByOrderIdInternal(orderId: String): List<OrderItem> {
        return try {
            val snapshot = orderItemsCollection
                .whereEqualTo("orderId", orderId)
                .get()
                .await()
            
            snapshot.documents.mapNotNull { document ->
                document.toObject(OrderItem::class.java)?.apply {
                    id = document.id
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
} 