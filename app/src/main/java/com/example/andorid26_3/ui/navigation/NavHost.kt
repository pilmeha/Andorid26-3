package com.example.andorid26_3.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.example.andorid26_3.ui.details.DetailsScreen
import com.example.andorid26_3.ui.details.DetailsViewModel
import com.example.andorid26_3.ui.favorites.FavoritesScreen
import com.example.andorid26_3.ui.products.ProductsScreen
import com.example.andorid26_3.ui.products.ProductsViewModel

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                // Вкладка "Товары": подсвечиваем по ГРАФУ, не по листу
                NavigationBarItem(
                    selected = currentDestination?.hierarchy?.any { it.hasRoute<ProductsGraph>() } == true,
                    onClick = {
                        navController.navigate(ProductsGraph) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(Icons.Default.ShoppingCart, contentDescription = null) },
                    label = { Text("Товары") }
                )
                // Вкладка "Избранное"
                NavigationBarItem(
                    selected = currentDestination?.hierarchy?.any { it.hasRoute<FavoritesGraph>() } == true,
                    onClick = {
                        navController.navigate(FavoritesGraph) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(Icons.Default.Favorite, contentDescription = null) },
                    label = { Text("Избранное") }
                )
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ProductsGraph, // стартовый ГРАФ, а не лист
            modifier = Modifier.padding(innerPadding)
        ) {
            // --- ВКЛАДКА "ТОВАРЫ" ---
            navigation<ProductsGraph>(startDestination = ProductsRoute) { // ← граф и лист теперь разные
                composable<ProductsRoute> {
                    val viewModel: ProductsViewModel = viewModel()
                    ProductsScreen(
                        viewModel = viewModel,
                        onProductClick = { id ->
                            navController.navigate(ProductDetailsRoute(id))
                        }
                    )
                }
                composable<ProductDetailsRoute> { entry ->
                    val route = entry.toRoute<ProductDetailsRoute>()
                    val viewModel: DetailsViewModel = viewModel(
                        factory = DetailsViewModel.factory(route.productId)
                    )
                    DetailsScreen(
                        viewModel = viewModel,
                        onNavigateBack = { navController.navigateUp() }
                    )
                }
            }

            // --- ВКЛАДКА "ИЗБРАННОЕ" ---
            navigation<FavoritesGraph>(startDestination = FavoritesRoute) { // ← тоже граф ≠ лист
                composable<FavoritesRoute> {
                    FavoritesScreen()
                }
            }
        }
    }
}