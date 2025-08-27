package com.example.marketapp.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.RewriteQueriesToDropUnusedColumns
import kotlinx.coroutines.flow.Flow

@Dao
interface CartDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cartItem: CartItem): Long

    @Update
    suspend fun update(cartItem: CartItem)

    @Delete
    suspend fun delete(cartItem: CartItem)

    @Query("DELETE FROM cart_items")
    suspend fun deleteAll()

    @Query("DELETE FROM cart_items WHERE id = :cartItemId")
    suspend fun deleteById(cartItemId: Int)

    @Query("SELECT * FROM cart_items")
    fun getAllCartItems(): Flow<List<CartItem>>

    @Query("SELECT * FROM cart_items WHERE userId = :userId")
    fun getUserCartItems(userId: Int): Flow<List<CartItem>>

    @Query("SELECT COALESCE(SUM(quantity), 0) FROM cart_items")
    fun getCartItemsCount(): Flow<Int>

    @Query("SELECT * FROM cart_items WHERE productId = :productId LIMIT 1")
    suspend fun getCartItemByProductId(productId: Int): CartItem?

    @Transaction
    @RewriteQueriesToDropUnusedColumns
    @Query("""
        SELECT p.*, ci.quantity as cartQuantity, ci.id as cartItemId
        FROM products p
        INNER JOIN cart_items ci ON p.id = ci.productId
    """)
    fun getCartWithProducts(): Flow<List<CartWithProduct>>
} 