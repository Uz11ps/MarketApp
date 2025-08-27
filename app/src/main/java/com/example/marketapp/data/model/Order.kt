package com.example.marketapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.marketapp.data.OrderStatusEnum
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.PropertyName
import java.util.Date

/**
 * Класс для представления заказа в Firebase/Room
 */
@Entity(tableName = "orders")
data class Order(
    @PrimaryKey
    @DocumentId
    var id: String = "",
    
    @PropertyName("userId")
    var userId: String = "",
    
    @PropertyName("totalAmount")
    var totalAmount: Double = 0.0,
    
    @PropertyName("status")
    var status: String = OrderStatusEnum.PENDING.name,
    
    @PropertyName("orderDate")
    var orderDate: Date = Date(),
    
    @PropertyName("address")
    var address: String = "",
    
    @PropertyName("phone")
    var phone: String = ""
) {
    // Пустой конструктор требуется для Firebase
    constructor() : this("", "", 0.0, OrderStatusEnum.PENDING.name, Date(), "", "")
    
    /**
     * Возвращает статус заказа в виде enum
     */
    fun getStatusEnum(): OrderStatusEnum {
        return OrderStatusEnum.fromString(status)
    }
    
    /**
     * Устанавливает статус заказа из enum
     */
    fun setStatusEnum(statusEnum: OrderStatusEnum) {
        this.status = statusEnum.name
    }
    
    // Адаптеры для обратной совместимости с com.example.marketapp.data.Order
    val createdAt: Date get() = orderDate
    val updatedAt: Date get() = orderDate
    val phoneNumber: String get() = phone
} 