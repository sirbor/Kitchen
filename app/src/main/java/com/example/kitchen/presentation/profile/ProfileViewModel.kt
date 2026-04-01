package com.example.kitchen.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kitchen.domain.model.User
import com.example.kitchen.domain.model.UserPreferences
import com.example.kitchen.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadUser()
    }

    fun refreshUser() {
        loadUser()
    }

    private fun loadUser() {
        viewModelScope.launch {
            val user = repository.getCurrentUser()
            if (user != null) {
                _uiState.value = ProfileUiState.Success(user)
            } else {
                _uiState.value = ProfileUiState.Error("User not found")
            }
        }
    }

    fun updatePreferences(dietaryHabits: List<String>, addresses: List<com.example.kitchen.domain.model.Address>) {
        viewModelScope.launch {
            val currentState = _uiState.value
            if (currentState is ProfileUiState.Success) {
                val newPrefs = currentState.user.preferences.copy(
                    dietaryHabits = dietaryHabits,
                    savedAddresses = addresses
                )
                repository.updatePreferences(newPrefs)
                    .onSuccess { loadUser() }
            }
        }
    }

    fun updateProfile(displayName: String, bio: String, phoneNumber: String, skillLevel: String, dietaryGoals: String) {
        viewModelScope.launch {
            val currentState = _uiState.value
            if (currentState is ProfileUiState.Success) {
                val updatedUser = currentState.user.copy(
                    displayName = displayName,
                    bio = bio,
                    phoneNumber = phoneNumber,
                    skillLevel = skillLevel,
                    dietaryGoals = dietaryGoals
                )
                repository.updateProfile(updatedUser)
                    .onSuccess { loadUser() }
            }
        }
    }

    fun toggleSaveRecipe(recipeId: String) {
        viewModelScope.launch {
            val currentState = _uiState.value
            if (currentState is ProfileUiState.Success) {
                val currentCookbook = currentState.user.preferences.digitalCookbook
                val newCookbook = if (recipeId in currentCookbook) {
                    currentCookbook - recipeId
                } else {
                    currentCookbook + recipeId
                }
                val newPrefs = currentState.user.preferences.copy(digitalCookbook = newCookbook)
                repository.updatePreferences(newPrefs)
                    .onSuccess { loadUser() }
            }
        }
    }

    fun addPaymentMethod(payment: com.example.kitchen.domain.model.PaymentMethod) {
        viewModelScope.launch {
            val currentState = _uiState.value
            if (currentState is ProfileUiState.Success) {
                val newPayments = currentState.user.preferences.savedPayments + payment
                val newPrefs = currentState.user.preferences.copy(savedPayments = newPayments)
                repository.updatePreferences(newPrefs)
                    .onSuccess { loadUser() }
            }
        }
    }

    fun updateSettings(settings: com.example.kitchen.domain.model.AppSettings) {
        viewModelScope.launch {
            val currentState = _uiState.value
            if (currentState is ProfileUiState.Success) {
                val newPrefs = currentState.user.preferences.copy(appSettings = settings)
                repository.updatePreferences(newPrefs)
                    .onSuccess { loadUser() }
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
            _uiState.value = ProfileUiState.Error("Logged out")
        }
    }
}

sealed class ProfileUiState {
    object Loading : ProfileUiState()
    data class Success(val user: User) : ProfileUiState()
    data class Error(val message: String) : ProfileUiState()
}
