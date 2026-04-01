package com.example.kitchen.presentation.delivery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kitchen.domain.model.*
import com.example.kitchen.domain.repository.OrderRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class OrderViewModel(val repository: OrderRepository) : ViewModel() {

    private val _cartItems = MutableStateFlow<Map<Ingredient, Int>>(emptyMap())
    val cartItems: StateFlow<Map<Ingredient, Int>> = _cartItems.asStateFlow()

    private val _activeOrder = MutableStateFlow<Order?>(null)
    val activeOrder: StateFlow<Order?> = _activeOrder.asStateFlow()

    val subtotal: StateFlow<Double> = _cartItems.map { items -> 
        items.entries.sumOf { (ingredient, quantity) -> ingredient.price * quantity } 
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    val deliveryFee: StateFlow<Double> = MutableStateFlow(5.00) // Fixed fee for now

    val total: StateFlow<Double> = combine(subtotal, deliveryFee) { sub, fee -> sub + fee }
        .stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    val cartItemCount: StateFlow<Int> = _cartItems.map { it.values.sum() }
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    fun addToCart(ingredients: List<Ingredient>) {
        val current = _cartItems.value.toMutableMap()
        ingredients.forEach { ingredient ->
            current[ingredient] = (current[ingredient] ?: 0) + 1
        }
        _cartItems.value = current
    }
    
    fun incrementQuantity(ingredient: Ingredient) {
        val current = _cartItems.value.toMutableMap()
        current[ingredient] = (current[ingredient] ?: 0) + 1
        _cartItems.value = current
    }

    fun decrementQuantity(ingredient: Ingredient) {
        val current = _cartItems.value.toMutableMap()
        val count = current[ingredient] ?: 0
        if (count > 1) {
            current[ingredient] = count - 1
        } else {
            current.remove(ingredient)
        }
        _cartItems.value = current
    }

    fun removeFromCart(ingredient: Ingredient) {
        val current = _cartItems.value.toMutableMap()
        current.remove(ingredient)
        _cartItems.value = current
    }

    private val _orderPlacedEvent = MutableSharedFlow<Unit>()
    val orderPlacedEvent = _orderPlacedEvent.asSharedFlow()

    fun placeOrder(deliveryAddress: String) {
        viewModelScope.launch {
            try {
                val fee = deliveryFee.value
                val currentCart = _cartItems.value
                if (currentCart.isEmpty()) return@launch

                val flattenedList = currentCart.flatMap { (item, qty) -> List(qty) { item } }
                repository.placeOrder(flattenedList, deliveryAddress, fee).onSuccess { orderId ->
                    _cartItems.value = emptyMap()
                    trackOrder(orderId)
                    delay(500) // Give state some time
                    _orderPlacedEvent.emit(Unit)
                }.onFailure {
                    // Log error here in a real app
                }
            } catch (e: Exception) {
                // Log exception
            }
        }
    }

    private fun trackOrder(orderId: String) {
        viewModelScope.launch {
            repository.getActiveOrder(orderId).collect { order ->
                _activeOrder.value = order
            }
        }
    }
}
