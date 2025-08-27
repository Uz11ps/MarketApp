package com.example.marketapp.data.api

import com.example.marketapp.data.model.Order
import com.example.marketapp.data.model.OrderItem
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface OrderApiService {
    
    @GET("orders")
    suspend fun getUserOrders(@Query("userId") userId: String): List<Order>
    
    @GET("orders/{orderId}")
    suspend fun getOrderById(@Path("orderId") orderId: String): Order
    
    @POST("orders")
    suspend fun createOrder(@Body order: Order): Order
    
    @POST("orderItems")
    suspend fun createOrderItems(@Body orderItems: List<OrderItem>)
    
    @GET("orderItems")
    suspend fun getOrderItems(@Query("orderId") orderId: String): List<OrderItem>
    
    @PUT("orders/{orderId}/status")
    suspend fun updateOrderStatus(@Path("orderId") orderId: String, @Query("status") status: String)
} 