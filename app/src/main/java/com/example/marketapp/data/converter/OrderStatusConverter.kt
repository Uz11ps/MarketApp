package com.example.marketapp.data.converter

import androidx.room.TypeConverter
import com.example.marketapp.data.OrderStatusEnum

class OrderStatusConverter {
    @TypeConverter
    fun fromOrderStatus(status: OrderStatusEnum): String {
        return status.name
    }
    
    @TypeConverter
    fun toOrderStatus(statusString: String): OrderStatusEnum {
        return try {
            OrderStatusEnum.valueOf(statusString)
        } catch (e: IllegalArgumentException) {
            // Fallback to PENDING if status is invalid
            OrderStatusEnum.PENDING
        }
    }
} 