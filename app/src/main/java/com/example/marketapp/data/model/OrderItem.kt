package com.example.marketapp.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.PropertyName

/**
 * Класс для представления позиций заказа в Firebase/Room
 */
@Entity(
    tableName = "orderItems",
    foreignKeys = [
        ForeignKey(
            entity = Order::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("orderId")]
)
data class OrderItem(
    @PrimaryKey
    @DocumentId
    var id: String = "",
    
    @PropertyName("orderId")
    var orderId: String = "",
    
    @PropertyName("productId")
    var productId: String = "",
    
    @PropertyName("quantity")
    var quantity: Int = 0,
    
    @PropertyName("price")
    var price: Double = 0.0,
    
    @PropertyName("productName")
    var productName: String? = null,
    
    @PropertyName("productImage")
    var productImage: String? = null
) {
    constructor() : this("", "", "", 0, 0.0, null, null)  // Пустой конструктор для Firebase
    
    // Совместимость с legacy кодом
    val productIdInt: Int get() = productId.toIntOrNull() ?: 0
} 