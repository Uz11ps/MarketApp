package com.example.marketapp.data

/**
 * Перечисление для статусов заказа
 */
enum class OrderStatusEnum(val displayName: String) {
    // Основные статусы
    PENDING("В обработке"),
    CONFIRMED("Подтвержден"),
    SHIPPING("Доставляется"),
    DELIVERED("Доставлен"),
    CANCELLED("Отменен"),
    
    // Синонимы для совместимости с Firebase
    PLACED("Размещен"),
    PROCESSING("Обрабатывается"),
    SHIPPED("Отправлен"), 
    CANCELED("Отменен");
    
    companion object {
        /**
         * Преобразует строковый статус в enum
         */
        fun fromString(status: String): OrderStatusEnum {
            return try {
                valueOf(status.uppercase())
            } catch (e: Exception) {
                PENDING
            }
        }
    }
} 