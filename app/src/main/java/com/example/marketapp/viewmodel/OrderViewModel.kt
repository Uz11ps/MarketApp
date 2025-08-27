package com.example.marketapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marketapp.data.model.Order
import com.example.marketapp.data.model.OrderItem
import com.example.marketapp.data.repository.OrderRepository
import com.example.marketapp.di.ApiOrder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrderViewModel @Inject constructor(
    @ApiOrder private val orderRepository: OrderRepository
) : ViewModel() {

    private val _userOrders = MutableLiveData<List<Order>>()
    val userOrders: LiveData<List<Order>> = _userOrders

    private val _orderDetails = MutableLiveData<Order>()
    val orderDetails: LiveData<Order> = _orderDetails

    // Для обеспечения совместимости с currentOrder в OrderDetailsScreen
    val currentOrder: LiveData<Order> = _orderDetails

    private val _orderItems = MutableLiveData<List<OrderItem>>()
    val orderItems: LiveData<List<OrderItem>> = _orderItems

    private val _orderItemsWithDetails = MutableLiveData<List<Map<String, Any>>>()
    val orderItemsWithDetails: LiveData<List<Map<String, Any>>> = _orderItemsWithDetails

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    fun getUserOrders(userId: String) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                orderRepository.getUserOrders(userId).collect { orders ->
                    _userOrders.value = orders
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка при загрузке заказов: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    fun getOrderDetails(orderId: String) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val order = orderRepository.getOrderById(orderId)
                _orderDetails.value = order
                _isLoading.value = false
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка при загрузке деталей заказа: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    fun getOrderItems(orderId: String) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                orderRepository.getOrderItems(orderId).collect { items ->
                    _orderItems.value = items
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка при загрузке позиций заказа: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    fun getOrderItemsWithDetails(orderId: String) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                orderRepository.getOrderItemsWithProductDetails(orderId).collect { items ->
                    _orderItemsWithDetails.value = items.map { orderItem ->
                        mapOf(
                            "id" to (orderItem.id ?: ""),
                            "orderId" to (orderItem.orderId ?: ""),
                            "productId" to (orderItem.productId ?: ""),
                            "quantity" to orderItem.quantity,
                            "price" to orderItem.price,
                            "productName" to (orderItem.productName ?: ""),
                            "productImage" to (orderItem.productImage ?: "")
                        )
                    }
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка при загрузке деталей заказа: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    fun updateOrderStatus(orderId: String, status: String) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                orderRepository.updateOrderStatus(orderId, status)
                // Обновляем детали заказа после изменения статуса
                getOrderDetails(orderId)
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка при обновлении статуса заказа: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _errorMessage.value = ""
    }
} 