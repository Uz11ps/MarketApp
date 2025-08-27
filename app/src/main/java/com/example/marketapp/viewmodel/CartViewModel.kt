package com.example.marketapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marketapp.data.CartItem
import com.example.marketapp.data.CartWithProduct
import com.example.marketapp.data.Product
import com.example.marketapp.data.repository.CartRepository
import com.example.marketapp.data.repository.OrderRepository
import com.example.marketapp.data.repository.ProductRepository
import com.example.marketapp.di.FirebaseOrder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CartViewModel @Inject constructor(
    private val cartRepository: CartRepository,
    private val productRepository: ProductRepository,
    @FirebaseOrder private val orderRepository: OrderRepository
) : ViewModel() {

    private val _cartItems = MutableStateFlow<List<CartWithProduct>>(emptyList())
    val cartItems: StateFlow<List<CartWithProduct>> = _cartItems

    private val _cartItemsCount = MutableStateFlow(0)
    val cartItemsCount: StateFlow<Int> = _cartItemsCount

    private val _totalPrice = MutableStateFlow(0.0)
    val totalPrice: StateFlow<Double> = _totalPrice

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _isCreatingOrder = MutableStateFlow(false)
    val isCreatingOrder: StateFlow<Boolean> = _isCreatingOrder

    private val _errorMessage = MutableStateFlow<String>("")
    val errorMessage: StateFlow<String> = _errorMessage

    private val _orderCreated = MutableStateFlow(false)
    val orderCreated: StateFlow<Boolean> = _orderCreated

    init {
        loadCartItems()
        observeCartItemsCount()
    }

    private fun loadCartItems() {
        viewModelScope.launch {
            _isLoading.value = true
            cartRepository.getCartWithProducts()
                .catch { e ->
                    _error.value = e.message
                    _isLoading.value = false
                }
                .collectLatest { items ->
                    _cartItems.value = items
                    calculateTotalPrice(items)
                    _isLoading.value = false
                }
        }
    }

    private fun observeCartItemsCount() {
        viewModelScope.launch {
            cartRepository.getCartItemsCount()
                .catch { /* игнорируем ошибки */ }
                .collectLatest { count ->
                    _cartItemsCount.value = count ?: 0
                }
        }
    }

    private fun calculateTotalPrice(items: List<CartWithProduct>) {
        val total = items.sumOf { it.price * it.quantity }
        _totalPrice.value = total
    }

    fun addToCart(product: Product, quantity: Int = 1) {
        viewModelScope.launch {
            try {
                cartRepository.addToCart(
                    com.example.marketapp.data.model.Product(
                        id = product.id,
                        name = product.name,
                        price = product.price,
                        description = product.description,
                        categoryId = product.categoryId,
                        imageUrl = product.imageUrl
                    ), 
                    quantity
                )
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun updateCartItemQuantity(cartItem: CartItem, newQuantity: Int) {
        if (newQuantity <= 0) {
            removeFromCart(cartItem)
            return
        }

        viewModelScope.launch {
            try {
                val updatedItem = cartItem.copy(quantity = newQuantity)
                cartRepository.updateCartItem(updatedItem)
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun removeFromCart(cartItem: CartItem) {
        viewModelScope.launch {
            try {
                cartRepository.removeFromCart(cartItem)
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            try {
                cartRepository.clearCart()
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun createOrder(userId: String, address: String = "", phoneNumber: String = "") {
        _isCreatingOrder.value = true
        _errorMessage.value = ""
        
        viewModelScope.launch {
            try {
                val cartItems = _cartItems.value
                if (cartItems.isNotEmpty()) {
                    val mappedCartItems = cartItems.map { cartWithProduct ->
                        com.example.marketapp.data.model.CartWithProduct(
                            cart = com.example.marketapp.data.model.Cart(
                                id = cartWithProduct.cartItemId,
                                productId = cartWithProduct.id.toString(),
                                quantity = cartWithProduct.quantity
                            ),
                            product = com.example.marketapp.data.model.Product(
                                id = cartWithProduct.id,
                                name = cartWithProduct.name,
                                price = cartWithProduct.price,
                                description = cartWithProduct.description,
                                categoryId = cartWithProduct.categoryId,
                                imageUrl = cartWithProduct.imageUrl
                            )
                        )
                    }
                    
                    val orderId = orderRepository.createOrder(userId, mappedCartItems, address, phoneNumber)
                    if (orderId > 0) {
                        // Очищаем корзину после успешного создания заказа
                        clearCart()
                        _orderCreated.value = true
                    }
                } else {
                    _errorMessage.value = "Корзина пуста. Невозможно создать заказ."
                }
            } catch (e: Exception) {
                _errorMessage.value = "Ошибка при создании заказа: ${e.message}"
            } finally {
                _isCreatingOrder.value = false
            }
        }
    }

    fun isProductInCart(productId: Int, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val result = cartRepository.isProductInCart(productId)
                onResult(result)
            } catch (e: Exception) {
                _error.value = e.message
                onResult(false)
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
} 