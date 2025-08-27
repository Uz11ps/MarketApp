package com.example.marketapp.viewmodel.state

import com.example.marketapp.data.Order

data class OrderUiState(
    val isLoading: Boolean = false,
    val orders: List<Order> = emptyList(),
    val error: String? = null
) 