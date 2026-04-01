package com.example.kitchen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.kitchen.domain.model.Ingredient
import com.example.kitchen.presentation.explore.ExploreUiState
import com.example.kitchen.presentation.explore.VendorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendorDetailScreen(
    vendorId: String,
    viewModel: VendorViewModel,
    onBack: () -> Unit,
    onAddToCart: (Ingredient) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val vendor = (uiState as? ExploreUiState.Success)?.vendors?.find { it.id == vendorId }
    val items by viewModel.selectedVendorItems.collectAsState()

    LaunchedEffect(vendorId) {
        viewModel.loadVendorItems(vendorId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(vendor?.name ?: "Store Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (vendor == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        AsyncImage(
                            model = vendor.imageUrl,
                            contentDescription = vendor.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentScale = ContentScale.Crop
                        )
                    }
                    
                    item {
                        Text(
                            text = "Store Inventory", 
                            style = MaterialTheme.typography.titleLarge, 
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(16.dp)
                        )
                    }

                    items(items) { item ->
                        Card(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp).fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(16.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = item.name, fontWeight = FontWeight.Bold)
                                    Text(text = "${item.amount} • $${String.format("%.2f", item.price)}", color = MaterialTheme.colorScheme.secondary)
                                }
                                IconButton(onClick = { onAddToCart(item) }) {
                                    Icon(Icons.Default.Add, contentDescription = "Add to Cart")
                                }
                            }
                        }
                    }
                    
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}
