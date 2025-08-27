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

/**
 * Реализация OrderRepository использующая Firebase Firestore
 */
class OrderRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : OrderRepository {
    
    companion object {
        private const val ORDERS_COLLECTION = "orders"
        private const val ORDER_ITEMS_COLLECTION = "orderItems"
    }
    
    override fun getUserOrders(userId: String): Flow<List<Order>> = flow {
        try {
            val snapshot = firestore.collection(ORDERS_COLLECTION)
                .whereEqualTo("userId", userId)
                .orderBy("orderDate", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .await()
            
            val orders = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Order::class.java)
            }
            emit(orders)
        } catch (e: Exception) {
            emit(emptyList())
        }
    }
    
    override suspend fun getOrderById(orderId: String): Order {
        return try {
            val doc = firestore.collection(ORDERS_COLLECTION).document(orderId).get().await()
            doc.toObject(Order::class.java) ?: throw Exception("Order not found")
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
            
            // Сохраняем заказ
            firestore.collection(ORDERS_COLLECTION).document(orderId).set(order).await()
            
            // Сохраняем элементы заказа
            val batch = firestore.batch()
            cartItems.forEach { item ->
                val itemId = UUID.randomUUID().toString()
                val orderItem = OrderItem(
                    id = itemId,
                    orderId = orderId,
                    productId = item.product.id.toString(),
                    quantity = item.cart.quantity,
                    price = item.product.price
                )
                
                val itemRef = firestore.collection(ORDER_ITEMS_COLLECTION).document(itemId)
                batch.set(itemRef, orderItem)
            }
            batch.commit().await()
            
            return orderId.hashCode().toLong()
        } catch (e: Exception) {
            throw e
        }
    }
    
    override fun getOrderItems(orderId: String): Flow<List<OrderItem>> = flow {
        try {
            val snapshot = firestore.collection(ORDER_ITEMS_COLLECTION)
                .whereEqualTo("orderId", orderId)
                .get()
                .await()
            
            val items = snapshot.documents.mapNotNull { doc ->
                doc.toObject(OrderItem::class.java)
            }
            emit(items)
        } catch (e: Exception) {
            emit(emptyList())
        }
    }
    
    override fun getOrderItemsWithProductDetails(orderId: String): Flow<List<OrderItem>> = flow {
        try {
            val orderItemsSnapshot = firestore.collection(ORDER_ITEMS_COLLECTION)
                .whereEqualTo("orderId", orderId)
                .get()
                .await()
            
            val orderItems = orderItemsSnapshot.documents.mapNotNull { doc ->
                doc.toObject(OrderItem::class.java)?.apply { 
                    id = doc.id 
                }
            }
            
            val itemsWithDetails = orderItems.map { item ->
                try {
                    val productDoc = firestore.collection("products")
                        .document(item.productId)
                        .get()
                        .await()
                    
                    item.apply {
                        productName = productDoc.getString("name") ?: "Неизвестный товар"
                        productImage = productDoc.getString("imageUrl") ?: ""
                    }
                } catch (e: Exception) {
                    // В случае ошибки сохраняем элемент без дополнительных данных
                    item
                }
            }
            
            emit(itemsWithDetails)
        } catch (e: Exception) {
            emit(emptyList())
        }
    }
    
    override suspend fun updateOrderStatus(orderId: String, status: String) {
        try {
            firestore.collection(ORDERS_COLLECTION)
                .document(orderId)
                .update("status", status)
                .await()
        } catch (e: Exception) {
            throw e
        }
    }
} 