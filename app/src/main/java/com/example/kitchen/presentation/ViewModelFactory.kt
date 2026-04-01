package com.example.kitchen.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.kitchen.domain.repository.AuthRepository
import com.example.kitchen.domain.repository.OrderRepository
import com.example.kitchen.domain.repository.RecipeRepository
import com.example.kitchen.domain.repository.VendorRepository
import com.example.kitchen.presentation.auth.LoginViewModel
import com.example.kitchen.presentation.delivery.OrderViewModel
import com.example.kitchen.presentation.explore.VendorViewModel
import com.example.kitchen.presentation.profile.ProfileViewModel
import com.example.kitchen.presentation.recipe.RecipeViewModel

@Suppress("UNCHECKED_CAST")
class ViewModelFactory(
    private val authRepository: AuthRepository,
    private val recipeRepository: RecipeRepository,
    private val orderRepository: OrderRepository,
    private val vendorRepository: VendorRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(LoginViewModel::class.java) -> {
                LoginViewModel(authRepository) as T
            }
            modelClass.isAssignableFrom(ProfileViewModel::class.java) -> {
                ProfileViewModel(authRepository) as T
            }
            modelClass.isAssignableFrom(RecipeViewModel::class.java) -> {
                RecipeViewModel(recipeRepository) as T
            }
            modelClass.isAssignableFrom(OrderViewModel::class.java) -> {
                OrderViewModel(orderRepository) as T
            }
            modelClass.isAssignableFrom(VendorViewModel::class.java) -> {
                VendorViewModel(vendorRepository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
