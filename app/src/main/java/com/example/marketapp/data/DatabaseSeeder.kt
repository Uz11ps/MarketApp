package com.example.marketapp.data

import android.content.Context
import com.example.marketapp.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DatabaseSeeder @Inject constructor(
    private val context: Context,
    private val productDao: ProductDao,
    private val categoryDao: CategoryDao
) {
    
    suspend fun seedDatabase() = withContext(Dispatchers.IO) {
        if (isDatabaseEmpty()) {
            seedCategories()
            seedProducts()
        }
    }
    
    private suspend fun isDatabaseEmpty(): Boolean {
        val productCount = productDao.getProductCount()
        return productCount == 0
    }
    
    private suspend fun seedCategories() {
        val categories = listOf(
            Category(name = "Электроника"),
            Category(name = "Одежда"),
            Category(name = "Книги"),
            Category(name = "Спорт"),
            Category(name = "Продукты"),
            Category(name = "Дом и сад")
        )
        
        categories.forEach { categoryDao.insert(it) }
    }
    
    private suspend fun seedProducts() {
        val electronicsId = categoryDao.getCategoryByName("Электроника")?.id ?: 1
        val clothesId = categoryDao.getCategoryByName("Одежда")?.id ?: 2
        val booksId = categoryDao.getCategoryByName("Книги")?.id ?: 3
        val sportsId = categoryDao.getCategoryByName("Спорт")?.id ?: 4
        val foodId = categoryDao.getCategoryByName("Продукты")?.id ?: 5
        val homeId = categoryDao.getCategoryByName("Дом и сад")?.id ?: 6
        
        val products = listOf(
            Product(
                name = "Смартфон XYZ Pro",
                price = 49999.0,
                description = "Мощный смартфон с 6.5 дюймовым экраном, 8 ГБ RAM и 128 ГБ памяти",
                categoryId = electronicsId,
                imageUrl = "https://picsum.photos/id/1/500"
            ),
            Product(
                name = "Ноутбук Ultra Book",
                price = 89999.0,
                description = "Тонкий и легкий ноутбук с процессором Intel i7 и 16 ГБ RAM",
                categoryId = electronicsId,
                imageUrl = "https://picsum.photos/id/2/500"
            ),
            Product(
                name = "Беспроводные наушники Bass+",
                price = 7999.0,
                description = "Наушники с активным шумоподавлением и отличным звучанием басов",
                categoryId = electronicsId,
                imageUrl = "https://picsum.photos/id/3/500"
            ),
            Product(
                name = "Джинсы Classic",
                price = 3999.0,
                description = "Классические джинсы из прочного денима",
                categoryId = clothesId,
                imageUrl = "https://picsum.photos/id/4/500"
            ),
            Product(
                name = "Свитер Wool",
                price = 2499.0,
                description = "Теплый свитер из натуральной шерсти",
                categoryId = clothesId,
                imageUrl = "https://picsum.photos/id/5/500"
            ),
            Product(
                name = "Гарри Поттер и философский камень",
                price = 599.0,
                description = "Первая книга из серии о юном волшебнике",
                categoryId = booksId,
                imageUrl = "https://picsum.photos/id/6/500"
            ),
            Product(
                name = "1984",
                price = 499.0,
                description = "Знаменитый роман-антиутопия Джорджа Оруэлла",
                categoryId = booksId,
                imageUrl = "https://picsum.photos/id/7/500"
            ),
            Product(
                name = "Гантели 5 кг (пара)",
                price = 1999.0,
                description = "Набор гантелей для домашних тренировок",
                categoryId = sportsId,
                imageUrl = "https://picsum.photos/id/8/500"
            ),
            Product(
                name = "Скакалка спортивная",
                price = 799.0,
                description = "Скакалка с регулируемой длиной и удобными ручками",
                categoryId = sportsId,
                imageUrl = "https://picsum.photos/id/9/500"
            ),
            Product(
                name = "Кофе зерновой Arabica",
                price = 899.0,
                description = "Зерновой кофе премиум качества, 250 гр",
                categoryId = foodId,
                imageUrl = "https://picsum.photos/id/10/500"
            ),
            Product(
                name = "Шоколад Dark 85%",
                price = 299.0,
                description = "Горький шоколад с высоким содержанием какао",
                categoryId = foodId,
                imageUrl = "https://picsum.photos/id/11/500"
            ),
            Product(
                name = "Набор кастрюль", 
                price = 5999.0,
                description = "Набор из 5 кастрюль разного объема с крышками",
                categoryId = homeId,
                imageUrl = "https://picsum.photos/id/12/500"
            ),
            Product(
                name = "Подушка ортопедическая",
                price = 1999.0,
                description = "Ортопедическая подушка с эффектом памяти",
                categoryId = homeId,
                imageUrl = "https://picsum.photos/id/13/500"
            ),
            Product(
                name = "Планшет SuperTab",
                price = 29999.0,
                description = "10-дюймовый планшет с яркий IPS дисплеем и мощным процессором",
                categoryId = electronicsId,
                imageUrl = "https://picsum.photos/id/14/500"
            ),
            Product(
                name = "Кроссовки SportRun",
                price = 4999.0,
                description = "Легкие беговые кроссовки с дышащим верхом",
                categoryId = sportsId,
                imageUrl = "https://picsum.photos/id/15/500"
            )
        )
        
        products.forEach { productDao.insert(it) }
    }
} 