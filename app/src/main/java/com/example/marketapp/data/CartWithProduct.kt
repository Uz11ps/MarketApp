package com.example.marketapp.data

import androidx.room.ColumnInfo

data class CartWithProduct(
    // Поля из Product
    val id: Int,
    val name: String,
    val price: Double,
    val description: String,
    val categoryId: Int,
    @ColumnInfo(name = "localImageRes") val localImageRes: Int? = null,
    val imageUrl: String,
    
    // Поля из CartItem
    @ColumnInfo(name = "cartQuantity")
    val quantity: Int,
    
    @ColumnInfo(name = "cartItemId")
    val cartItemId: Int
) {
    fun toProduct() = Product(
        id = id,
        name = name,
        description = description,
        price = price,
        imageUrl = imageUrl,
        categoryId = categoryId
    )
    
    fun toCartItem() = CartItem(
        id = cartItemId,
        productId = id,
        quantity = quantity
    )
} 