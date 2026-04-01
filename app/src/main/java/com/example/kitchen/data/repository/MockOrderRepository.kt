package com.example.kitchen.data.repository

import com.example.kitchen.domain.model.*
import com.example.kitchen.domain.repository.OrderRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import java.util.UUID

/**
 * STUDY PROJECT NOTE:
 * This repository handles order lifecycle and historical records.
 * It simulates a courier's movement during delivery.
 */
class MockOrderRepository : OrderRepository {
    private val orders = MutableStateFlow<List<Order>>(initialHistory)
    private val activeOrders = mutableMapOf<String, MutableStateFlow<Order>>()

    override fun getActiveOrder(orderId: String): Flow<Order?> {
        val orderFlow = activeOrders.getOrPut(orderId) {
            MutableStateFlow(Order(orderId, emptyList(), OrderStatus.PLACED))
        }
        
        return flow {
            var currentOrder = orderFlow.value
            emit(currentOrder)

            // Status simulation sequence
            val sequence = listOf(
                OrderStatus.PLACED,
                OrderStatus.PREPARING,
                OrderStatus.PICKED_UP,
                OrderStatus.DELIVERING,
                OrderStatus.COMPLETED
            )

            for (status in sequence) {
                if (status.ordinal <= currentOrder.status.ordinal) continue
                
                delay(3000) // Delay between phases
                
                val newLocation = if (status == OrderStatus.DELIVERING) {
                    Location(-1.2833, 36.8167) 
                } else null
                
                currentOrder = currentOrder.copy(
                    status = status,
                    courierLocation = newLocation,
                    estimatedArrivalMinutes = maxOf(0, currentOrder.estimatedArrivalMinutes - 3)
                )
                orderFlow.value = currentOrder
                emit(currentOrder)
                
                if (status == OrderStatus.DELIVERING) {
                    // Moving simulation
                    repeat(3) { i ->
                        delay(2000)
                        currentOrder = currentOrder.copy(
                            courierLocation = Location(-1.2833 + (i * 0.002), 36.8167 + (i * 0.002)),
                            estimatedArrivalMinutes = maxOf(0, currentOrder.estimatedArrivalMinutes - 2)
                        )
                        orderFlow.value = currentOrder
                        emit(currentOrder)
                    }
                }
            }
            
            // Sync with history
            orders.value = orders.value.map { if (it.id == orderId) currentOrder else it }
        }
    }

    override suspend fun placeOrder(items: List<Ingredient>, deliveryAddress: String, deliveryFee: Double): Result<String> {
        delay(1000)
        val orderId = UUID.randomUUID().toString().take(8)
        val newOrder = Order(
            id = orderId,
            items = items,
            status = OrderStatus.PLACED,
            estimatedArrivalMinutes = 20,
            deliveryAddress = deliveryAddress,
            deliveryFee = deliveryFee
        )
        // Add to history immediately so it shows up in Order History screen
        orders.value = listOf(newOrder) + orders.value
        activeOrders[orderId] = MutableStateFlow(newOrder)
        return Result.success(orderId)
    }

    override fun getOrderHistory(): Flow<List<Order>> = orders.asStateFlow()

    companion object {
        private val initialHistory = listOf(
            Order(
                id = "ORD-001",
                items = listOf(Ingredient("Sourdough", "1", price = 3.0)),
                status = OrderStatus.COMPLETED,
                deliveryAddress = "University Ave 1",
                deliveryFee = 2.5,
                estimatedArrivalMinutes = 0
            ),
            Order(
                id = "ORD-002",
                items = listOf(
                    Ingredient("Blueberries", "100g", price = 3.0),
                    Ingredient("Granola", "50g", price = 2.0)
                ),
                status = OrderStatus.COMPLETED,
                deliveryAddress = "Central Square 5",
                deliveryFee = 1.5,
                estimatedArrivalMinutes = 0
            )
        )
    }
}
