package com.example.kitchen

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kitchen.presentation.delivery.OrderViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

/**
 * STUDY PROJECT NOTE:
 * This screen demonstrates the integration of Google Maps SDK with Jetpack Compose.
 * It uses dummy coordinates to simulate real-time tracking of a delivery courier
 * moving towards the user's home.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    viewModel: OrderViewModel,
    onBack: () -> Unit
) {
    val activeOrder by viewModel.activeOrder.collectAsState()
    
    // Fixed Mock User Location
    val userHome = LatLng(-1.2833, 36.8167)

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(userHome, 14f)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Delivery Tracking") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Actual Google Map (Requires API Key in local.properties)
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState
            ) {
                // User Marker
                Marker(
                    state = MarkerState(position = userHome),
                    title = "Home",
                    snippet = "Delivery point"
                )

                // Courier Marker
                activeOrder?.courierLocation?.let { loc ->
                    Marker(
                        state = MarkerState(position = LatLng(loc.latitude, loc.longitude)),
                        title = "Courier",
                        snippet = "Your order is on the way!"
                    )
                }
            }

            // Status Overlay
            activeOrder?.let { order ->
                Card(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(24.dp)
                        .fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "Order #${order.id}", fontWeight = FontWeight.Bold)
                            Text(text = order.status.name, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Estimated Arrival: ${order.estimatedArrivalMinutes} mins")
                        
                        val progress = when(order.status) {
                            com.example.kitchen.domain.model.OrderStatus.PLACED -> 0.1f
                            com.example.kitchen.domain.model.OrderStatus.PREPARING -> 0.3f
                            com.example.kitchen.domain.model.OrderStatus.PICKED_UP -> 0.6f
                            com.example.kitchen.domain.model.OrderStatus.DELIVERING -> 0.8f
                            com.example.kitchen.domain.model.OrderStatus.COMPLETED -> 1.0f
                            com.example.kitchen.domain.model.OrderStatus.RETURNED -> 0.0f
                        }
                        
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                        )
                        Text(text = "Rider is delivering your ingredients.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Card(modifier = Modifier.padding(32.dp)) {
                    Text("No active order tracked.", modifier = Modifier.padding(16.dp))
                }
            }
        }
    }
}
