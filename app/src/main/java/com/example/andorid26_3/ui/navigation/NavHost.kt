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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
    var scrollToTopEvent by remember { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentDestination?.hierarchy
                        ?.any { it.hasRoute<ProductsGraph>() } == true,
                    onClick = {
                        val onProductsTab = currentDestination?.hierarchy
                            ?.any { it.hasRoute<ProductsGraph>() } == true
                        if (onProductsTab) {
                            // Уже на вкладке — вернуться к списку и скролл вверх
                            navController.popBackStack(ProductsRoute, inclusive = false)
                            scrollToTopEvent++
                        } else {
                            navController.navigate(ProductsGraph) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    icon = { Icon(Icons.Default.ShoppingCart, contentDescription = null) },
                    label = { Text("Товары") }
                )
                NavigationBarItem(
                    selected = currentDestination?.hierarchy
                        ?.any { it.hasRoute<FavoritesGraph>() } == true,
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
            startDestination = ProductsGraph,
            modifier = Modifier.padding(innerPadding)
        ) {
            navigation<ProductsGraph>(startDestination = ProductsRoute) {
                composable<ProductsRoute> {
                    val viewModel: ProductsViewModel = viewModel()
                    ProductsScreen(
                        viewModel = viewModel,
                        scrollToTopEvent = scrollToTopEvent,
                        onProductClick = { navController.navigate(ProductDetailsRoute(it)) }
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

            navigation<FavoritesGraph>(startDestination = FavoritesRoute) {
                composable<FavoritesRoute> {
                    FavoritesScreen(
                        onProductClick = { id ->
                            // ⚠️ Откроется в графе "Товары" — вкладка переключится на "Товары"
                            navController.navigate(ProductDetailsRoute(id))
                        }
                    )
                }
            }
        }
    }
}