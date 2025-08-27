package com.example.marketapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.marketapp.ui.screens.AddProductScreen
import com.example.marketapp.ui.screens.CartScreen
import com.example.marketapp.ui.screens.EditProfileScreen
import com.example.marketapp.ui.screens.ForgotPasswordScreen
import com.example.marketapp.ui.screens.HomeScreen
import com.example.marketapp.ui.screens.LoginScreen
import com.example.marketapp.ui.screens.OrderDetailsScreen
import com.example.marketapp.ui.screens.OrdersScreen
import com.example.marketapp.ui.screens.ProductDetailsScreen
import com.example.marketapp.ui.screens.ProductListScreen
import com.example.marketapp.ui.screens.ProfileScreen
import com.example.marketapp.ui.screens.RegisterScreen
import com.example.marketapp.ui.screens.SplashScreen
import com.example.marketapp.viewmodel.AuthViewModel
import com.example.marketapp.viewmodel.OrderViewModel

@Composable
fun AppNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel = hiltViewModel(),
    startDestination: String = Screens.Splash.route
) {
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()
    
    // Перенаправление на основе статуса аутентификации
    LaunchedEffect(isLoggedIn) {
        // Пропускаем перенаправление для SplashScreen, там своя логика
        if (navController.currentDestination?.route == Screens.Splash.route) {
            return@LaunchedEffect
        }
        
        if (isLoggedIn && navController.currentDestination?.route in listOf(
                Screens.Login.route,
                Screens.Register.route,
                Screens.ForgotPassword.route
            )
        ) {
            navController.navigate(Screens.Home.route) {
                popUpTo(Screens.Login.route) { inclusive = true }
            }
        } else if (!isLoggedIn && navController.currentDestination?.route !in listOf(
                Screens.Login.route,
                Screens.Register.route,
                Screens.ForgotPassword.route,
                Screens.Splash.route
            )
        ) {
            navController.navigate(Screens.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        // Splash Screen
        composable(route = Screens.Splash.route) {
            SplashScreen(navController = navController)
        }
        
        // Экраны аутентификации
        composable(route = Screens.Login.route) {
            LoginScreen(navController = navController)
        }
        
        composable(route = Screens.Register.route) {
            RegisterScreen(navController = navController)
        }
        
        composable(route = Screens.ForgotPassword.route) {
            ForgotPasswordScreen(navController = navController)
        }
        
        // Основные экраны
        composable(route = Screens.Home.route) {
            HomeScreen(navController = navController)
        }
        
        composable(route = Screens.ProductList.route) {
            ProductListScreen(navController = navController)
        }
        
        composable(
            route = Screens.ProductDetails.route + "/{productId}",
            arguments = listOf(navArgument("productId") { type = NavType.IntType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getInt("productId") ?: -1
            ProductDetailsScreen(
                productId = productId,
                navController = navController
            )
        }
        
        composable(route = Screens.AddProduct.route) {
            AddProductScreen(navController = navController)
        }
        
        composable(route = Screens.Cart.route) {
            CartScreen(navController = navController)
        }
        
        // Профиль и заказы
        composable(route = Screens.Profile.route) {
            ProfileScreen(navController = navController)
        }
        
        composable(route = Screens.EditProfile.route) {
            EditProfileScreen(navController = navController)
        }
        
        composable(route = Screens.Orders.route) {
            OrdersScreen(navController = navController)
        }
        
        composable(
            route = Screens.OrderDetails.route + "/{orderId}",
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
            val orderViewModel: OrderViewModel = hiltViewModel()
            OrderDetailsScreen(
                orderId = orderId,
                orderViewModel = orderViewModel,
                navController = navController
            )
        }
        
        /* Временно закомментированные экраны, которые будут реализованы позже
        composable(route = Screens.Checkout.route) {
            CheckoutScreen(navController = navController)
        }
        
        // Дополнительные экраны
        composable(route = Screens.Search.route) {
            SearchScreen(navController = navController)
        }
        
        composable(route = Screens.Categories.route) {
            CategoriesScreen(navController = navController)
        }
        
        composable(route = Screens.Favorites.route) {
            FavoritesScreen(navController = navController)
        }
        */
    }
} 