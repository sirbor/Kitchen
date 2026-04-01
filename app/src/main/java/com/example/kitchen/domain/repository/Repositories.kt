package com.example.kitchen.domain.repository

import com.example.kitchen.domain.model.*
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun signInWithGoogle(): Result<User>
    suspend fun signInWithApple(): Result<User>
    suspend fun signInWithEmail(email: String, password: String): Result<User>
    suspend fun signUp(name: String, email: String, phone: String, password: String): Result<User>
    suspend fun signInWithPhone(phoneNumber: String): Result<User>
    suspend fun getCurrentUser(): User?
    suspend fun updatePreferences(preferences: UserPreferences): Result<Unit>
    suspend fun updateProfile(user: User): Result<Unit>
    fun getUserReviews(userId: String): Flow<List<Review>>
    suspend fun signOut()
}

interface RecipeRepository {
    fun getRecipes(): Flow<List<Recipe>>
    suspend fun getRecipeById(id: String): Recipe?
    suspend fun createRecipe(recipe: Recipe): Result<Unit>
    suspend fun searchRecipes(query: String): List<Recipe>
    suspend fun toggleLike(recipeId: String): Result<Unit>
    suspend fun addComment(recipeId: String, text: String): Result<Unit>
}

interface OrderRepository {
    fun getActiveOrder(orderId: String): Flow<Order?>
    suspend fun placeOrder(items: List<Ingredient>, deliveryAddress: String, deliveryFee: Double): Result<String>
    fun getOrderHistory(): Flow<List<Order>>
}

interface VendorRepository {
    fun getVendors(): Flow<List<Vendor>>
    suspend fun getVendorById(id: String): Vendor?
    suspend fun getVendorItems(vendorId: String): List<Ingredient>
}
