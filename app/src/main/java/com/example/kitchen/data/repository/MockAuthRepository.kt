package com.example.kitchen.data.repository

import com.example.kitchen.domain.model.*
import com.example.kitchen.domain.repository.AuthRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * STUDY PROJECT NOTE:
 * This repository is a Mock implementation. In a production app, this would
 * communicate with Firebase Authentication or a REST API.
 */
class MockAuthRepository : AuthRepository {
    private var currentUser: User? = null

    override suspend fun signInWithEmail(email: String, password: String): Result<User> {
        delay(1000)
        val user = createMockUser(email, "Chef Apprentice")
        currentUser = user
        return Result.success(user)
    }

    override suspend fun signUp(name: String, email: String, phone: String, password: String): Result<User> {
        delay(1500)
        val user = createMockUser(email, name).copy(phoneNumber = phone)
        currentUser = user
        return Result.success(user)
    }

    private fun createMockUser(email: String, name: String): User {
        return User(
            uid = "study_user_123",
            email = email,
            displayName = name,
            photoUrl = "https://images.unsplash.com/photo-1583394838336-acd977730f90?q=80&w=200&h=200&auto=format&fit=crop",
            bio = "I'm a student using the Kitchen app to master digital cooking and logistics!",
            phoneNumber = "+1 555 0123",
            skillLevel = "Beginner",
            dietaryGoals = "Learn to cook healthy meals",
            favoriteCuisines = listOf("Italian", "Mexican"),
            rating = 5.0,
            reviewsCount = 1,
            loyaltyPoints = 250,
            preferences = UserPreferences(
                dietaryHabits = listOf("Vegetarian"),
                savedAddresses = listOf(
                    Address("a1", "Home", "University Ave 1", "Study City", "Leave at the front desk"),
                    Address("a2", "Work", "Central Square 5", "Study City")
                ),
                savedPayments = listOf(
                    PaymentMethod("p1", "Primary Visa", "Visa", "4242", "12/26"),
                    PaymentMethod("p2", "Student Wallet", "Digital Wallet", "9876", "N/A")
                ),
                rewards = listOf(
                    Reward("r1", "WELCOME50", "Get 50% off your first order", 50.0, "2026-12-31"),
                    Reward("r2", "FREESHIP", "Free delivery on next 3 orders", 5.0, "2026-06-30")
                )
            )
        )
    }

    override suspend fun signInWithGoogle(): Result<User> = signInWithEmail("google.user@example.com", "n/a")
    override suspend fun signInWithApple(): Result<User> = signInWithEmail("apple.user@example.com", "n/a")
    override suspend fun signInWithPhone(phoneNumber: String): Result<User> = signInWithEmail("phone.user@example.com", "n/a")

    override suspend fun getCurrentUser(): User? = currentUser

    override suspend fun updatePreferences(preferences: UserPreferences): Result<Unit> {
        delay(500)
        currentUser = currentUser?.copy(preferences = preferences)
        return Result.success(Unit)
    }

    override suspend fun updateProfile(user: User): Result<Unit> {
        delay(500)
        currentUser = user
        return Result.success(Unit)
    }

    override fun getUserReviews(userId: String): Flow<List<Review>> = flowOf(
        listOf(
            Review("r1", "Professor Cook", null, 5, "Excellent progress on your first recipe!", System.currentTimeMillis() - 86400000, userId),
            Review("r2", "You", null, 5, "The local farm ingredients were fresh.", System.currentTimeMillis() - 43200000, "vendor_v3", isSentByMe = true)
        )
    )

    override suspend fun signOut() {
        currentUser = null
    }
}
