package com.example.marketapp.ui.navigation

sealed class Screens(val route: String) {
    // Splash
    object Splash : Screens("splash")
    
    // Аутентификация
    object Login : Screens("login")
    object Register : Screens("register")
    object ForgotPassword : Screens("forgot_password")
    
    // Основные экраны
    object Home : Screens("home")
    object ProductList : Screens("product_list")
    object ProductDetails : Screens("product_details")
    object AddProduct : Screens("add_product")
    object Cart : Screens("cart")
    object Checkout : Screens("checkout")
    
    // Профиль
    object Profile : Screens("profile")
    object EditProfile : Screens("edit_profile")
    object Orders : Screens("orders")
    object OrderDetails : Screens("order_details")
    
    // Другие
    object Search : Screens("search")
    object Categories : Screens("categories")
    object Favorites : Screens("favorites")
} 