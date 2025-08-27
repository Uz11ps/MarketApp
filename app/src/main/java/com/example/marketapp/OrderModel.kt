package com.example.marketapp

import java.util.Date

data class OrderModel(
    val id: Int,
    val customerId: Int,
    val orderDate: Date
)
