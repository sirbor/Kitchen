package com.example.kitchen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kitchen.domain.model.Ingredient
import com.example.kitchen.domain.model.Recipe
import com.example.kitchen.presentation.recipe.RecipeViewModel
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecipeStudioScreen(
    viewModel: RecipeViewModel,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val ingredients = remember { mutableStateListOf(Ingredient("", "")) }
    val instructions = remember { mutableStateListOf("") }
    val selectedTags = remember { mutableStateListOf<String>() }
    
    val availableTags = listOf("Italian", "Vegan", "Keto", "Breakfast", "Dessert", "Quick", "Healthy")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recipe Studio") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(text = "Basic Info", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Recipe Title") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))
                Text(text = "Dietary & Category Tags", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableTags.forEach { tag ->
                        FilterChip(
                            selected = tag in selectedTags,
                            onClick = {
                                if (tag in selectedTags) selectedTags.remove(tag) else selectedTags.add(tag)
                            },
                            label = { Text(tag) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Ingredients", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { ingredients.add(Ingredient("", "")) }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Ingredient")
                    }
                }
                ingredients.forEachIndexed { index, ingredient ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextField(
                            value = ingredient.name,
                            onValueChange = { ingredients[index] = ingredient.copy(name = it) },
                            label = { Text("Item") },
                            modifier = Modifier.weight(1f)
                        )
                        TextField(
                            value = ingredient.amount,
                            onValueChange = { ingredients[index] = ingredient.copy(amount = it) },
                            label = { Text("Amount") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Spacer(modifier = Modifier.height(24.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Instructions", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { instructions.add("") }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Step")
                    }
                }
                instructions.forEachIndexed { index, step ->
                    OutlinedTextField(
                        value = step,
                        onValueChange = { instructions[index] = it },
                        label = { Text("Step ${index + 1}") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = {
                        val newRecipe = Recipe(
                            id = UUID.randomUUID().toString(),
                            title = title,
                            author = "You",
                            imageUrl = "https://images.unsplash.com/photo-1490645935967-10de6ba17061?q=80&w=800&auto=format&fit=crop",
                            description = description,
                            ingredients = ingredients.toList(),
                            instructions = instructions.toList(),
                            tags = selectedTags.toList()
                        )
                        viewModel.createRecipe(newRecipe)
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = title.isNotBlank() && ingredients.all { it.name.isNotBlank() }
                ) {
                    Text("Publish Recipe")
                }
            }
        }
    }
}
