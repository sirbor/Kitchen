package com.example.kitchen.data.repository

import com.example.kitchen.domain.model.Ingredient
import com.example.kitchen.domain.model.Location
import com.example.kitchen.domain.model.Vendor
import com.example.kitchen.domain.repository.VendorRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * STUDY PROJECT NOTE:
 * This repository provides a mock list of local vendors.
 * Each vendor has a dummy 'location' used to calculate simulated distances.
 */
class MockVendorRepository : VendorRepository {
    private val _vendors = MutableStateFlow(dummyVendors)

    override fun getVendors(): Flow<List<Vendor>> = _vendors.asStateFlow()

    override suspend fun getVendorById(id: String): Vendor? {
        delay(300)
        return _vendors.value.find { it.id == id }
    }

    override suspend fun getVendorItems(vendorId: String): List<Ingredient> {
        delay(300)
        return dummyItems[vendorId] ?: emptyList()
    }

    companion object {
        private val dummyVendors = listOf(
            Vendor(
                id = "v1",
                name = "City Supermarket",
                imageUrl = "https://images.unsplash.com/photo-1542838132-92c53300491e?q=80&w=800&auto=format&fit=crop",
                categories = listOf("Supermarket", "Groceries"),
                deliveryFee = 2.50,
                estimatedDeliveryTime = "15-25 min",
                location = Location(-1.2833, 36.8167)
            ),
            Vendor(
                id = "v2",
                name = "The Italian Deli",
                imageUrl = "https://images.unsplash.com/photo-1504674900247-0877df9cc836?q=80&w=800&auto=format&fit=crop",
                categories = listOf("Specialty", "Italian", "Meat"),
                deliveryFee = 4.00,
                estimatedDeliveryTime = "20-40 min",
                location = Location(-1.2850, 36.8200)
            ),
            Vendor(
                id = "v3",
                name = "Organic Green Farm",
                imageUrl = "https://images.unsplash.com/photo-1488459716781-31db52582fe9?q=80&w=800&auto=format&fit=crop",
                categories = listOf("Organic", "Produce", "Vegan"),
                deliveryFee = 3.00,
                estimatedDeliveryTime = "30-50 min",
                location = Location(-1.2900, 36.8100)
            ),
            Vendor(
                id = "v4",
                name = "Asia Market",
                imageUrl = "https://images.unsplash.com/photo-1534483509719-3ffeadbd140a?q=80&w=800&auto=format&fit=crop",
                categories = listOf("Spices", "Asian", "Market"),
                deliveryFee = 2.00,
                estimatedDeliveryTime = "10-20 min",
                location = Location(-1.2800, 36.8300)
            ),
            Vendor(
                id = "v5",
                name = "Premium Butcher",
                imageUrl = "https://images.unsplash.com/photo-1607623273573-7acc3f007c78?q=80&w=800&auto=format&fit=crop",
                categories = listOf("Meat", "Premium"),
                deliveryFee = 5.00,
                estimatedDeliveryTime = "25-35 min",
                location = Location(-1.2750, 36.8150)
            ),
            Vendor(
                id = "v6",
                name = "Baker's Choice",
                imageUrl = "https://images.unsplash.com/photo-1509440159596-0249088772ff?q=80&w=800&auto=format&fit=crop",
                categories = listOf("Bakery", "Sweets"),
                deliveryFee = 1.50,
                estimatedDeliveryTime = "10-15 min",
                location = Location(-1.2880, 36.8250)
            )
        )

        private val dummyItems = mapOf(
            "v1" to listOf(
                Ingredient("Fresh Tagliatelle", "200g", price = 4.50, vendorId = "v1"),
                Ingredient("Heavy Cream", "100ml", price = 2.00, vendorId = "v1"),
                Ingredient("Parmesan", "50g", price = 3.50, vendorId = "v1"),
                Ingredient("Sourdough", "1 loaf", price = 5.00, vendorId = "v1"),
                Ingredient("Avocado", "1", price = 1.50, vendorId = "v1"),
                Ingredient("Butter", "50g", price = 1.50, vendorId = "v1"),
                Ingredient("Feta Cheese", "100g", price = 4.00, vendorId = "v1")
            ),
            "v2" to listOf(
                Ingredient("Black Truffle", "50g", price = 12.00, vendorId = "v2")
            ),
            "v3" to listOf(
                Ingredient("Frozen Berries", "1 cup", price = 3.50, vendorId = "v3"),
                Ingredient("Granola", "50g", price = 2.00, vendorId = "v3"),
                Ingredient("Quinoa", "1 cup", price = 3.00, vendorId = "v3"),
                Ingredient("Blueberries", "100g", price = 3.00, vendorId = "v3")
            ),
            "v4" to listOf(
                Ingredient("Ramen Noodles", "1 pack", price = 2.00, vendorId = "v4"),
                Ingredient("Miso Paste", "2 tbsp", price = 4.00, vendorId = "v4"),
                Ingredient("Green Curry Paste", "2 tbsp", price = 3.00, vendorId = "v4")
            ),
            "v5" to listOf(
                Ingredient("Ground Beef", "200g", price = 5.00, vendorId = "v5"),
                Ingredient("Pepperoni", "100g", price = 3.50, vendorId = "v5")
            ),
            "v6" to listOf(
                Ingredient("Dark Chocolate", "100g", price = 4.00, vendorId = "v6")
            )
        )
    }
}
