package com.example.kitchen.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kitchen.domain.model.User
import com.example.kitchen.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onGoogleSignIn() {
        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            repository.signInWithGoogle()
                .onSuccess { user -> _uiState.value = LoginUiState.Success(user) }
                .onFailure { error -> _uiState.value = LoginUiState.Error(error.message ?: "Unknown error") }
        }
    }

    fun onAppleSignIn() {
        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            repository.signInWithApple()
                .onSuccess { user -> _uiState.value = LoginUiState.Success(user) }
                .onFailure { error -> _uiState.value = LoginUiState.Error(error.message ?: "Unknown error") }
        }
    }

    fun onEmailSignIn(email: String, pass: String) {
        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            repository.signInWithEmail(email, pass)
                .onSuccess { user -> _uiState.value = LoginUiState.Success(user) }
                .onFailure { error -> _uiState.value = LoginUiState.Error(error.message ?: "Unknown error") }
        }
    }

    fun onSignUp(name: String, email: String, phone: String, pass: String) {
        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            repository.signUp(name, email, phone, pass)
                .onSuccess { user -> _uiState.value = LoginUiState.Success(user) }
                .onFailure { error -> _uiState.value = LoginUiState.Error(error.message ?: "Unknown error") }
        }
    }

    fun onPhoneSignIn(phone: String) {
        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            repository.signInWithPhone(phone)
                .onSuccess { user -> _uiState.value = LoginUiState.Success(user) }
                .onFailure { error -> _uiState.value = LoginUiState.Error(error.message ?: "Unknown error") }
        }
    }
}

sealed class LoginUiState {
    object Idle : LoginUiState()
    object Loading : LoginUiState()
    data class Success(val user: User) : LoginUiState()
    data class Error(val message: String) : LoginUiState()
}
