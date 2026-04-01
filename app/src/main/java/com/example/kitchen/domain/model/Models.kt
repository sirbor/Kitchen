package com.example.kitchen.domain.model

data class User(
    val uid: String,
    val email: String?,
    val displayName: String?,
    val photoUrl: String?,
    val phoneNumber: String? = null,
    val bio: String? = null,
    val skillLevel: String? = "Beginner",
    val dietaryGoals: String? = null,
    val favoriteCuisines: List<String> = emptyList(),
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val recipesCreatedCount: Int = 0,
    val rating: Double = 0.0,
    val reviewsCount: Int = 0,
    val loyaltyPoints: Int = 0,
    val preferences: UserPreferences = UserPreferences()
)

data class Review(
    val id: String,
    val authorName: String,
    val authorPhotoUrl: String?,
    val rating: Int,
    val content: String,
    val timestamp: Long,
    val targetUserId: String,
    val isSentByMe: Boolean = false
)

data class Address(
    val id: String,
    val label: String, // e.g., "Home", "Work"
    val street: String,
    val city: String,
    val notes: String? = null
)

data class PaymentMethod(
    val id: String,
    val label: String, // e.g., "Primary Visa"
    val provider: String, // e.g., "Visa", "Mastercard"
    val lastFour: String,
    val expiry: String
)

data class Reward(
    val id: String,
    val code: String,
    val description: String,
    val discountAmount: Double,
    val expiryDate: String
)

data class AppSettings(
    val notificationsEnabled: Boolean = true,
    val darkModeEnabled: Boolean = false,
    val language: String = "English"
)

data class UserPreferences(
    val dietaryHabits: List<String> = emptyList(),
    val savedAddresses: List<Address> = emptyList(),
    val savedPayments: List<PaymentMethod> = emptyList(),
    val rewards: List<Reward> = emptyList(),
    val digitalCookbook: List<String> = emptyList(), // IDs of saved recipes
    val appSettings: AppSettings = AppSettings()
)

data class Vendor(
    val id: String,
    val name: String,
    val imageUrl: String,
    val categories: List<String>,
    val deliveryFee: Double,
    val estimatedDeliveryTime: String,
    val location: Location? = null
)

data class Ingredient(
    val name: String,
    val amount: String,
    val isAvailable: Boolean = true,
    val price: Double = 0.0,
    val vendorId: String? = null
)

data class Comment(
    val id: String,
    val authorName: String,
    val text: String,
    val timestamp: Long
)

data class Recipe(
    val id: String,
    val title: String,
    val author: String,
    val imageUrl: String,
    val description: String,
    val ingredients: List<Ingredient>,
    val instructions: List<String>,
    val tags: List<String> = emptyList(),
    val likes: Int = 0,
    val isLikedByMe: Boolean = false,
    val comments: List<Comment> = emptyList()
)

data class Order(
    val id: String,
    val items: List<Ingredient>,
    val status: OrderStatus = OrderStatus.PLACED,
    val courierLocation: Location? = null,
    val estimatedArrivalMinutes: Int = 15,
    val deliveryAddress: String = "",
    val deliveryFee: Double = 0.0,
    val subtotal: Double = items.sumOf { it.price }
) {
    val total: Double get() = subtotal + deliveryFee
}

enum class OrderStatus {
    PLACED,
    PREPARING,
    PICKED_UP,
    DELIVERING,
    COMPLETED,
    RETURNED
}

data class Location(val latitude: Double, val longitude: Double)
