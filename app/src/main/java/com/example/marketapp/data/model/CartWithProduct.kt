package com.example.marketapp.data.model

/**
 * Класс, объединяющий CartItem и Product для использования в репозиториях
 */
data class CartWithProduct(
    val cart: Cart,
    val product: Product
) {
    val price: Double
        get() = product.price
        
    val quantity: Int
        get() = cart.quantity
}

/**
 * Вспомогательный класс для элемента корзины
 */
data class Cart(
    val id: Int = 0,
    val userId: String = "",
    val productId: String = "",
    val quantity: Int = 0
) 