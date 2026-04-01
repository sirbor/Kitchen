package com.example.kitchen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.kitchen.domain.model.Vendor
import com.example.kitchen.presentation.explore.ExploreUiState
import com.example.kitchen.presentation.explore.VendorViewModel
import kotlin.math.*

/**
 * STUDY PROJECT NOTE:
 * This screen demonstrates how to use mock location data to calculate distances.
 * It uses a fixed 'Mock User Home' to compare against vendor coordinates.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    viewModel: VendorViewModel,
    onVendorClick: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val vendors by viewModel.filteredVendors.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    // Mock User Location for study calculations
    val userLat = -1.2833
    val userLon = 36.8167

    Scaffold(
        topBar = {
            Column {
                TopAppBar(title = { Text("Explore Local Stores") })
                SearchBar(
                    query = searchQuery,
                    onQueryChange = { viewModel.onSearchQueryChange(it) },
                    onSearch = { },
                    active = false,
                    onActiveChange = { },
                    placeholder = { Text("Search stores or categories...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) { }
            }
        }
    ) { padding ->
        BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val state = uiState) {
                is ExploreUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is ExploreUiState.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        if (searchQuery.isBlank()) {
                            item {
                                Text("Nearby You", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    items(vendors.sortedBy { v: Vendor -> calculateDistance(userLat, userLon, v.location?.latitude ?: 0.0, v.location?.longitude ?: 0.0) }) { vendor ->
                                        VendorCard(
                                            vendor = vendor,
                                            distance = calculateDistance(userLat, userLon, vendor.location?.latitude ?: 0.0, vendor.location?.longitude ?: 0.0),
                                            onClick = { onVendorClick(vendor.id) }
                                        )
                                    }
                                }
                            }
                            item {
                                val categories = vendors.flatMap { it.categories }.distinct()
                                Text("Popular Categories", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(categories) { category ->
                                        AssistChip(
                                            onClick = { viewModel.onSearchQueryChange(category) },
                                            label = { Text(category) }
                                        )
                                    }
                                }
                            }
                        } else {
                            item {
                                Text("Search Results", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            }
                            items(vendors) { vendor ->
                                VendorCard(
                                    vendor = vendor,
                                    distance = calculateDistance(userLat, userLon, vendor.location?.latitude ?: 0.0, vendor.location?.longitude ?: 0.0),
                                    onClick = { onVendorClick(vendor.id) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
                is ExploreUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = state.message, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
fun VendorCard(vendor: Vendor, distance: Double, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .then(if (modifier == Modifier) Modifier.width(240.dp) else Modifier)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            AsyncImage(
                model = vendor.imageUrl,
                contentDescription = vendor.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.padding(12.dp)) {
                Text(text = vendor.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn, 
                        contentDescription = null, 
                        modifier = Modifier.size(14.dp), 
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${String.format("%.1f", distance)} km • ${vendor.estimatedDeliveryTime}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Text(text = "Delivery Fee: $${String.format("%.2f", vendor.deliveryFee)}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

/**
 * Haversine formula to calculate mock distance between two points.
 */
fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371 // Radius of the earth in km
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return r * c
}
