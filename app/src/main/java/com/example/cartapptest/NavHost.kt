package com.example.cartapptest

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.cart.cart.CartRoute
import com.example.cart.catalog.CatalogRoute

@Composable
fun ProductsNavHost(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Route.Catalog.path
    ) {
        composable(Route.Catalog.path) {
            CatalogRoute(
                onOpenCart = { navController.navigate(Route.Cart.path) }
            )
        }
        composable(Route.Cart.path) {
            CartRoute(
                onBack = { navController.popBackStack() }
            )
        }
    }
}