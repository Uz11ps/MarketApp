package com.example.marketapp.ui.theme

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.marketapp.ProductDetailActivity
import com.example.marketapp.data.AppDatabase
import com.example.marketapp.data.repository.ProductRepositoryImpl
import com.example.marketapp.viewmodel.ProductViewModel
import com.example.marketapp.viewmodel.ProductViewModelFactory

@Composable
fun ProductListScreen(
    viewModel: ProductViewModel = viewModel(
        factory = ProductViewModelFactory(
            ProductRepositoryImpl(AppDatabase.getDatabase(LocalContext.current).productDao())
        )
    )
) {
    val context = LocalContext.current

    // Текущий список продуктов (после всех фильтров) из viewModel
    val products by viewModel.products.collectAsState()

    // Локальные переменные для полей ввода
    var searchQuery by remember { mutableStateOf("") }
    var minPrice by remember { mutableStateOf("") }
    var maxPrice by remember { mutableStateOf("") }
    var showExpensiveOnly by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // --- Поле поиска (обновляет список "на лету") ---
        TextField(
            value = searchQuery,
            onValueChange = {
                searchQuery = it
                // При каждом изменении текста вызываем обновление поиска
                // viewModel.updateSearchQuery(it)
                // Пока метод не реализован, просто обновляем локальную переменную
            },
            label = { Text("Поиск по названию") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // --- Поля для мин/макс цены (обновляют список "на лету") ---
        Row(modifier = Modifier.fillMaxWidth()) {

            TextField(
                value = minPrice,
                onValueChange = {
                    minPrice = it
                    // При каждом изменении пересчитываем фильтр
                    // val min = it.toDoubleOrNull() ?: 0.0
                    // val max = maxPrice.toDoubleOrNull() ?: Double.MAX_VALUE
                    // viewModel.updatePriceRange(min, max)
                    // Пока метод не реализован, просто обновляем локальную переменную
                },
                label = { Text("Мин. цена") },
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(8.dp))

            TextField(
                value = maxPrice,
                onValueChange = {
                    maxPrice = it
                    // val min = minPrice.toDoubleOrNull() ?: 0.0
                    // val max = it.toDoubleOrNull() ?: Double.MAX_VALUE
                    // viewModel.updatePriceRange(min, max)
                    // Пока метод не реализован, просто обновляем локальную переменную
                },
                label = { Text("Макс. цена") },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // --- Чекбокс "Только дороже 50" (сразу обновляет список) ---
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = showExpensiveOnly,
                onCheckedChange = { isChecked ->
                    showExpensiveOnly = isChecked
                    // viewModel.updateShowExpensiveOnly(isChecked)
                    // Пока метод не реализован, просто обновляем локальную переменную
                }
            )
            Text(text = "Только дороже 50")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Список товаров ---
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(products) { product ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .clickable {
                            // Переход к детальному экрану
                            val intent = Intent(context, ProductDetailActivity::class.java).apply {
                                putExtra("productId", product.id)
                            }
                            context.startActivity(intent)
                        },
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = product.name,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Цена: ${product.price} ₽",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = product.description ?: "",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}
