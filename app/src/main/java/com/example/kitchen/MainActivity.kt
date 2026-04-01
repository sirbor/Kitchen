package com.example.kitchen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.kitchen.data.repository.MockAuthRepository
import com.example.kitchen.data.repository.MockOrderRepository
import com.example.kitchen.data.repository.MockRecipeRepository
import com.example.kitchen.data.repository.MockVendorRepository
import com.example.kitchen.presentation.ViewModelFactory
import com.example.kitchen.presentation.auth.LoginViewModel
import com.example.kitchen.presentation.delivery.OrderViewModel
import com.example.kitchen.presentation.explore.VendorViewModel
import com.example.kitchen.presentation.profile.ProfileViewModel
import com.example.kitchen.presentation.recipe.RecipeViewModel
import com.example.kitchen.ui.theme.KitchenTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val authRepository = MockAuthRepository()
    private val recipeRepository = MockRecipeRepository()
    private val orderRepository = MockOrderRepository()
    private val vendorRepository = MockVendorRepository()
    
    private val viewModelFactory by lazy { 
        ViewModelFactory(authRepository, recipeRepository, orderRepository, vendorRepository) 
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KitchenTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    KitchenApp(viewModelFactory)
                }
            }
        }
    }
}

sealed class BottomNavItem(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Feed : BottomNavItem("recipe_list", "Feed", Icons.Default.Home)
    object Explore : BottomNavItem("explore", "Explore", Icons.Default.Search)
    object Cart : BottomNavItem("cart", "Cart", Icons.Default.ShoppingCart)
    object Profile : BottomNavItem("profile", "Profile", Icons.Default.Person)
}

@Composable
fun KitchenApp(factory: ViewModelFactory) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    // Shared ViewModels for state across screens
    val recipeViewModel: RecipeViewModel = viewModel(factory = factory)
    val orderViewModel: OrderViewModel = viewModel(factory = factory)
    val vendorViewModel: VendorViewModel = viewModel(factory = factory)
    val profileViewModel: ProfileViewModel = viewModel(factory = factory)

    val cartItemCount by orderViewModel.cartItemCount.collectAsState()

    val items = listOf(
        BottomNavItem.Feed,
        BottomNavItem.Explore,
        BottomNavItem.Cart,
        BottomNavItem.Profile
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomNav = currentDestination?.route in items.map { it.route }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (showBottomNav) {
                NavigationBar {
                    items.forEach { screen ->
                        NavigationBarItem(
                            icon = {
                                if (screen == BottomNavItem.Cart && cartItemCount > 0) {
                                    BadgedBox(badge = { Badge { Text(cartItemCount.toString()) } }) {
                                        Icon(screen.icon, contentDescription = screen.title)
                                    }
                                } else {
                                    Icon(screen.icon, contentDescription = screen.title)
                                }
                            },
                            label = { Text(screen.title) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "login",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("login") {
                val loginViewModel: LoginViewModel = viewModel(factory = factory)
                LoginScreen(
                    viewModel = loginViewModel,
                    onLoginSuccess = {
                        navController.navigate("recipe_list") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onNavigateToRegister = { navController.navigate("register") }
                )
            }
            composable("register") {
                val loginViewModel: LoginViewModel = viewModel(factory = factory)
                RegisterScreen(
                    viewModel = loginViewModel,
                    onRegisterSuccess = {
                        navController.navigate("recipe_list") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("profile") {
                ProfileScreen(
                    viewModel = profileViewModel,
                    onBack = { navController.popBackStack() },
                    onNavigateToAddresses = { navController.navigate("addresses") },
                    onNavigateToCookbook = { navController.navigate("cookbook") },
                    onNavigateToOrderHistory = { navController.navigate("order_history") },
                    onNavigateToReviews = { navController.navigate("reviews") },
                    onNavigateToPayments = { navController.navigate("payments") },
                    onNavigateToRewards = { navController.navigate("rewards") },
                    onNavigateToSettings = { navController.navigate("settings") },
                    onNavigateToSupport = { navController.navigate("support") },
                    onNavigateToReturns = { navController.navigate("returns") },
                    onSignOut = {
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
            composable("payments") {
                PaymentMethodsScreen(
                    viewModel = profileViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("rewards") {
                RewardsScreen(
                    viewModel = profileViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("settings") {
                SettingsScreen(
                    viewModel = profileViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("support") {
                SupportScreen(onBack = { navController.popBackStack() })
            }
            composable("returns") {
                ReturnsScreen(onBack = { navController.popBackStack() })
            }
            composable("reviews") {
                ReviewsScreen(
                    viewModel = profileViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("addresses") {
                AddressesScreen(
                    viewModel = profileViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("cookbook") {
                CookbookScreen(
                    profileViewModel = profileViewModel,
                    recipeViewModel = recipeViewModel,
                    onRecipeClick = { recipeId ->
                        navController.navigate("recipe_detail/$recipeId")
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("order_history") {
                OrderHistoryScreen(
                    viewModel = orderViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("recipe_list") {
                RecipeListScreen(
                    viewModel = recipeViewModel,
                    profileViewModel = profileViewModel,
                    onRecipeClick = { recipeId ->
                        navController.navigate("recipe_detail/$recipeId")
                    }
                )
            }
            composable("recipe_studio") {
                RecipeStudioScreen(
                    viewModel = recipeViewModel,
                    onBack = {
                        scope.launch { snackbarHostState.showSnackbar("Recipe published successfully!") }
                        navController.popBackStack()
                    }
                )
            }
            composable("recipe_detail/{recipeId}") { backStackEntry ->
                val recipeId = backStackEntry.arguments?.getString("recipeId") ?: ""
                RecipeDetailScreen(
                    recipeId = recipeId,
                    viewModel = recipeViewModel,
                    profileViewModel = profileViewModel,
                    onBack = { navController.popBackStack() },
                    onAddToCart = { recipe ->
                        orderViewModel.addToCart(recipe.ingredients)
                        scope.launch { snackbarHostState.showSnackbar("Added ingredients to cart!") }
                        navController.navigate("cart")
                    }
                )
            }
            composable("explore") {
                ExploreScreen(
                    viewModel = vendorViewModel,
                    onVendorClick = { vendorId ->
                        navController.navigate("vendor_detail/$vendorId")
                    }
                )
            }
            composable("vendor_detail/{vendorId}") { backStackEntry ->
                val vendorId = backStackEntry.arguments?.getString("vendorId") ?: ""
                VendorDetailScreen(
                    vendorId = vendorId,
                    viewModel = vendorViewModel,
                    onBack = { navController.popBackStack() },
                    onAddToCart = { ingredient ->
                        orderViewModel.addToCart(listOf(ingredient))
                        scope.launch { snackbarHostState.showSnackbar("Added ${ingredient.name} to cart!") }
                    }
                )
            }
            composable("cart") {
                CartScreen(
                    viewModel = orderViewModel,
                    onBack = { navController.popBackStack() },
                    onProceedToCheckout = {
                        navController.navigate("checkout")
                    }
                )
            }
            composable("checkout") {
                CheckoutScreen(
                    viewModel = orderViewModel,
                    onBack = { navController.popBackStack() },
                    onOrderPlaced = {
                        scope.launch { snackbarHostState.showSnackbar("Order placed! Tracking live now.") }
                        navController.navigate("map") {
                            popUpTo("cart") { inclusive = true }
                        }
                    }
                )
            }
            composable("map") {
                MapScreen(
                    viewModel = orderViewModel,
                    onBack = { navController.navigate("recipe_list") {
                        popUpTo("recipe_list") { inclusive = true }
                    } }
                )
            }
        }
    }
}
