package com.example.marketapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.marketapp.ui.navigation.AppNavigation
import com.example.marketapp.ui.navigation.Screens
import com.example.marketapp.ui.theme.MarketAppTheme
import com.example.marketapp.viewmodel.CartViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MarketAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen()
                }
            }
        }
    }
}

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val route: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(cartViewModel: CartViewModel = hiltViewModel()) {
    val navController = rememberNavController()
    val cartItemsCount by cartViewModel.cartItemsCount.collectAsState()
    val items = listOf(
        BottomNavItem("Главная", Icons.Default.Home, Screens.Home.route),
        BottomNavItem("Товары", Icons.Default.List, Screens.ProductList.route),
        BottomNavItem("Корзина", Icons.Default.ShoppingCart, Screens.Cart.route),
        BottomNavItem("Заказы", Icons.Default.History, Screens.Orders.route),
        BottomNavItem("Профиль", Icons.Default.Person, Screens.Profile.route)
    )
    
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    
    // Определяем, нужно ли показывать нижнюю навигацию
    val shouldShowBottomBar by remember(currentRoute) {
        derivedStateOf {
            when (currentRoute) {
                Screens.Splash.route,
                Screens.Login.route,
                Screens.Register.route, 
                Screens.ForgotPassword.route -> false
                else -> true
            }
        }
    }
    
    var selectedItemIndex by rememberSaveable { mutableStateOf(0) }
    
    Scaffold(
        bottomBar = {
            if (shouldShowBottomBar) {
                NavigationBar {
                    items.forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = selectedItemIndex == index,
                            onClick = {
                                selectedItemIndex = index
                                navigateToTab(navController, item.route)
                            },
                            label = { Text(item.label) },
                            icon = {
                                if (item.route == Screens.Cart.route && cartItemsCount > 0) {
                                    BadgedBox(
                                        badge = { Badge { Text(text = cartItemsCount.toString()) } }
                                    ) {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = item.label
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.label
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        AppNavigation(
            navController = navController,
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    bottom = if (shouldShowBottomBar) innerPadding.calculateBottomPadding() else 0.dp
                )
        )
    }
}

fun navigateToTab(navController: NavController, route: String) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
