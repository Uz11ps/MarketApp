package com.example.marketapp.viewmodel.state

import com.example.marketapp.data.OrderItem

data class OrderItemsUiState(
    val isLoading: Boolean = false,
    val orderItems: List<OrderItem> = emptyList(),
    val error: String? = null
) 