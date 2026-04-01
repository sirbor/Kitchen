package com.example.kitchen.presentation.recipe

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kitchen.domain.model.Recipe
import com.example.kitchen.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import kotlinx.coroutines.flow.*

class RecipeViewModel(private val repository: RecipeRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _uiState = MutableStateFlow<RecipeUiState>(RecipeUiState.Loading)
    val uiState: StateFlow<RecipeUiState> = _uiState.asStateFlow()

    val filteredRecipes: StateFlow<List<Recipe>> = combine(_uiState, _searchQuery) { state, query ->
        if (state is RecipeUiState.Success) {
            if (query.isBlank()) {
                state.recipes
            } else {
                state.recipes.filter { recipe ->
                    recipe.title.contains(query, ignoreCase = true) ||
                    recipe.author.contains(query, ignoreCase = true) ||
                    recipe.tags.any { it.contains(query, ignoreCase = true) }
                }
            }
        } else {
            emptyList()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        loadRecipes()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    private fun loadRecipes() {
        viewModelScope.launch {
            repository.getRecipes().collect { recipes ->
                _uiState.value = RecipeUiState.Success(recipes)
            }
        }
    }

    fun createRecipe(recipe: Recipe) {
        viewModelScope.launch {
            repository.createRecipe(recipe)
        }
    }

    fun toggleLike(recipeId: String) {
        viewModelScope.launch {
            repository.toggleLike(recipeId)
        }
    }

    fun addComment(recipeId: String, text: String) {
        viewModelScope.launch {
            repository.addComment(recipeId, text)
        }
    }
}

sealed class RecipeUiState {
    object Loading : RecipeUiState()
    data class Success(val recipes: List<Recipe>) : RecipeUiState()
    data class Error(val message: String) : RecipeUiState()
}
