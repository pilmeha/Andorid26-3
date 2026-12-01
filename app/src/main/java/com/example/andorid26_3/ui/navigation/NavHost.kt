package com.example.andorid26_3.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.andorid26_3.ui.details.DetailsScreen
import com.example.andorid26_3.ui.details.DetailsViewModel
import com.example.andorid26_3.ui.products.ProductsScreen
import com.example.andorid26_3.ui.products.ProductsViewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.navigation
import com.example.andorid26_3.ui.favorites.FavoritesScreen

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {

                NavigationBarItem(
                    selected = currentDestination?.hierarchy?.any { it.hasRoute<ProductsRoute>() } == true,
                    onClick = {
                        navController.navigate(ProductsRoute) {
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
                // Сюда позже добавишь второй лист
                NavigationBarItem(
                    selected = currentDestination?.hierarchy?.any { it.hasRoute<FavoritesRoute>() } == true,
                    onClick = {
                        navController.navigate(FavoritesRoute) {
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
            startDestination = ProductsRoute,
            modifier = Modifier.padding(innerPadding)
        ) {
            navigation<ProductsRoute>(startDestination = ProductsRoute) {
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

            navigation<FavoritesRoute>(startDestination = FavoritesRoute) {
                composable<FavoritesRoute> {
                    FavoritesScreen()
                }
            }
        }
    }
}