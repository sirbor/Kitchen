package com.example.kitchen.data.repository

import com.example.kitchen.domain.model.Comment
import com.example.kitchen.domain.model.Ingredient
import com.example.kitchen.domain.model.Recipe
import com.example.kitchen.domain.repository.RecipeRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import java.util.UUID

/**
 * STUDY PROJECT NOTE:
 * This repository manages a collection of dummy recipes in memory.
 * It demonstrates how to handle real-time updates using Kotlin StateFlow.
 */
class MockRecipeRepository : RecipeRepository {
    private val _recipes = MutableStateFlow(dummyRecipes)

    override fun getRecipes(): Flow<List<Recipe>> = _recipes.asStateFlow()

    override suspend fun getRecipeById(id: String): Recipe? {
        delay(300)
        return _recipes.value.find { it.id == id }
    }

    override suspend fun createRecipe(recipe: Recipe): Result<Unit> {
        delay(800)
        _recipes.value = _recipes.value + recipe
        return Result.success(Unit)
    }

    override suspend fun searchRecipes(query: String): List<Recipe> {
        delay(200)
        return _recipes.value.filter { it.title.contains(query, ignoreCase = true) }
    }

    override suspend fun toggleLike(recipeId: String): Result<Unit> {
        _recipes.value = _recipes.value.map { recipe ->
            if (recipe.id == recipeId) {
                val newLikeStatus = !recipe.isLikedByMe
                val newLikesCount = if (newLikeStatus) recipe.likes + 1 else recipe.likes - 1
                recipe.copy(isLikedByMe = newLikeStatus, likes = newLikesCount)
            } else {
                recipe
            }
        }
        return Result.success(Unit)
    }

    override suspend fun addComment(recipeId: String, text: String): Result<Unit> {
        _recipes.value = _recipes.value.map { recipe ->
            if (recipe.id == recipeId) {
                val newComment = Comment(
                    id = UUID.randomUUID().toString(),
                    authorName = "You",
                    text = text,
                    timestamp = System.currentTimeMillis()
                )
                recipe.copy(comments = recipe.comments + newComment)
            } else {
                recipe
            }
        }
        return Result.success(Unit)
    }

    companion object {
        private val dummyRecipes = listOf(
            Recipe(
                id = "1",
                title = "Classic Truffle Pasta",
                author = "Chef Marco",
                imageUrl = "https://images.unsplash.com/photo-1523905330026-b8bd1f5f320e?q=80&w=800&auto=format&fit=crop",
                description = "Luxurious pasta with black truffle shavings and a creamy parmesan sauce.",
                ingredients = listOf(
                    Ingredient("Fresh Tagliatelle", "200g", price = 4.50, vendorId = "v1"),
                    Ingredient("Black Truffle", "50g", price = 12.00, vendorId = "v2"),
                    Ingredient("Heavy Cream", "100ml", price = 2.00, vendorId = "v1"),
                    Ingredient("Parmesan", "50g", price = 3.50, vendorId = "v1")
                ),
                instructions = listOf("Boil water", "Heat cream", "Toss pasta"),
                tags = listOf("Italian", "Luxury", "Vegetarian"),
                likes = 1240,
                isLikedByMe = true
            ),
            Recipe(
                id = "2",
                title = "Healthy Avocado Toast",
                author = "Jane Doe",
                imageUrl = "https://images.unsplash.com/photo-1525351484163-7529414344d8?q=80&w=800&auto=format&fit=crop",
                description = "Creamy avocado on toasted sourdough bread with red pepper flakes.",
                ingredients = listOf(
                    Ingredient("Sourdough", "2 slices", price = 3.00, vendorId = "v1"),
                    Ingredient("Avocado", "1", price = 1.50, vendorId = "v1")
                ),
                instructions = listOf("Toast bread", "Mash avocado", "Spread and season"),
                tags = listOf("Breakfast", "Healthy", "Vegan"),
                likes = 890,
                isLikedByMe = false
            ),
            Recipe(
                id = "3",
                title = "Hearty Miso Ramen",
                author = "Kenji",
                imageUrl = "https://images.unsplash.com/photo-1569718212165-3a8278d5f624?q=80&w=800&auto=format&fit=crop",
                description = "Traditional miso ramen with a rich broth and perfectly soft-boiled eggs.",
                ingredients = listOf(
                    Ingredient("Ramen Noodles", "1 pack", price = 2.00, vendorId = "v4"),
                    Ingredient("Miso Paste", "2 tbsp", price = 4.00, vendorId = "v4")
                ),
                instructions = listOf("Prep broth", "Cook noodles", "Assemble"),
                tags = listOf("Japanese", "Comfort Food"),
                likes = 3420,
                isLikedByMe = true
            ),
            Recipe(
                id = "4",
                title = "Spicy Street Tacos",
                author = "Carlos",
                imageUrl = "https://images.unsplash.com/photo-1504674900247-0877df9cc836?q=80&w=800&auto=format&fit=crop",
                description = "Authentic Mexican street tacos with spicy beef and fresh lime.",
                ingredients = listOf(
                    Ingredient("Corn Tortillas", "3", price = 1.00, vendorId = "v1"),
                    Ingredient("Ground Beef", "200g", price = 5.00, vendorId = "v5")
                ),
                instructions = listOf("Cook beef", "Warm tortillas", "Add toppings"),
                tags = listOf("Mexican", "Spicy", "Quick"),
                likes = 560
            ),
            Recipe(
                id = "5",
                title = "Berry Smoothie Bowl",
                author = "Emma",
                imageUrl = "https://images.unsplash.com/photo-1490645935967-10de6ba17061?q=80&w=800&auto=format&fit=crop",
                description = "Refreshing smoothie bowl packed with antioxidants and crunch.",
                ingredients = listOf(
                    Ingredient("Frozen Berries", "1 cup", price = 3.50, vendorId = "v3"),
                    Ingredient("Granola", "50g", price = 2.00, vendorId = "v3")
                ),
                instructions = listOf("Blend berries", "Pour into bowl", "Top with granola"),
                tags = listOf("Breakfast", "Vegan", "Healthy"),
                likes = 720
            ),
            Recipe(
                id = "6",
                title = "Chocolate Lava Cake",
                author = "Chef Julia",
                imageUrl = "https://images.unsplash.com/photo-1563805042-7684c019e1cb?q=80&w=800&auto=format&fit=crop",
                description = "Gooey chocolate center with a light sponge exterior.",
                ingredients = listOf(
                    Ingredient("Dark Chocolate", "100g", price = 4.00, vendorId = "v6"),
                    Ingredient("Butter", "50g", price = 1.50, vendorId = "v1")
                ),
                instructions = listOf("Melt choc and butter", "Mix with eggs", "Bake for 12 mins"),
                tags = listOf("Dessert", "Chocolate", "Indulgent"),
                likes = 910
            ),
            Recipe(
                id = "7",
                title = "Quinoa Greek Salad",
                author = "Sophie",
                imageUrl = "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?q=80&w=800&auto=format&fit=crop",
                description = "A refreshing mix of quinoa, feta, olives, and crisp vegetables.",
                ingredients = listOf(
                    Ingredient("Quinoa", "1 cup", price = 3.00, vendorId = "v3"),
                    Ingredient("Feta Cheese", "100g", price = 4.00, vendorId = "v1")
                ),
                instructions = listOf("Cook quinoa", "Chop veggies", "Mix and season"),
                tags = listOf("Salad", "Healthy", "Vegetarian"),
                likes = 430
            ),
            Recipe(
                id = "8",
                title = "Homemade Pepperoni Pizza",
                author = "Luigi",
                imageUrl = "https://images.unsplash.com/photo-1513104890138-7c749659a591?q=80&w=800&auto=format&fit=crop",
                description = "Crispy crust topped with zesty tomato sauce and spicy pepperoni.",
                ingredients = listOf(
                    Ingredient("Pizza Dough", "1", price = 2.50, vendorId = "v1"),
                    Ingredient("Pepperoni", "100g", price = 3.50, vendorId = "v5")
                ),
                instructions = listOf("Roll dough", "Add sauce and toppings", "Bake at 250C"),
                tags = listOf("Italian", "Pizza", "Comfort Food"),
                likes = 1500
            ),
            Recipe(
                id = "9",
                title = "Green Thai Curry",
                author = "Sawatdee",
                imageUrl = "https://images.unsplash.com/photo-1455619452474-d2be8b1e70cd?q=80&w=800&auto=format&fit=crop",
                description = "Fragrant coconut-based curry with bamboo shoots and basil.",
                ingredients = listOf(
                    Ingredient("Green Curry Paste", "2 tbsp", price = 3.00, vendorId = "v4"),
                    Ingredient("Coconut Milk", "400ml", price = 2.50, vendorId = "v1")
                ),
                instructions = listOf("Fry paste", "Add milk and veggies", "Simmer until done"),
                tags = listOf("Thai", "Spicy", "Dinner"),
                likes = 820
            ),
            Recipe(
                id = "10",
                title = "Blueberry Pancakes",
                author = "Breakfast Club",
                imageUrl = "https://images.unsplash.com/photo-1528207776546-365bb710ee93?q=80&w=800&auto=format&fit=crop",
                description = "Fluffy buttermilk pancakes bursting with fresh blueberries.",
                ingredients = listOf(
                    Ingredient("Blueberries", "100g", price = 3.00, vendorId = "v3"),
                    Ingredient("Pancake Mix", "200g", price = 2.00, vendorId = "v1")
                ),
                instructions = listOf("Mix batter", "Add berries", "Cook on griddle"),
                tags = listOf("Breakfast", "Sweet", "Vegetarian"),
                likes = 1100
            )
        )
    }
}
