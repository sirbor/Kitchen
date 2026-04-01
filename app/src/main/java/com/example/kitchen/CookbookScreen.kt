package com.example.kitchen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kitchen.presentation.profile.ProfileUiState
import com.example.kitchen.presentation.profile.ProfileViewModel
import com.example.kitchen.presentation.recipe.RecipeUiState
import com.example.kitchen.presentation.recipe.RecipeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CookbookScreen(
    profileViewModel: ProfileViewModel,
    recipeViewModel: RecipeViewModel,
    onRecipeClick: (String) -> Unit,
    onBack: () -> Unit
) {
    val profileState by profileViewModel.uiState.collectAsState()
    val recipeState by recipeViewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Cookbook") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (profileState is ProfileUiState.Success && recipeState is RecipeUiState.Success) {
                val user = (profileState as ProfileUiState.Success).user
                val allRecipes = (recipeState as RecipeUiState.Success).recipes
                val savedRecipes = allRecipes.filter { it.id in user.preferences.digitalCookbook || it.author == "You" }
                val userDietaryHabits = user.preferences.dietaryHabits

                if (savedRecipes.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Your cookbook is empty.")
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(savedRecipes) { recipe ->
                            RecipeCard(
                                recipe = recipe,
                                userDietaryHabits = userDietaryHabits,
                                onClick = { onRecipeClick(recipe.id) },
                                onLikeClick = { recipeViewModel.toggleLike(recipe.id) }
                            )
                        }
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}
