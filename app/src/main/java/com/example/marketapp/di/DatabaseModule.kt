package com.example.marketapp.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.marketapp.data.AppDatabase
import com.example.marketapp.data.Product
import com.example.marketapp.data.ProductDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "market_database"
        )
        .addCallback(object : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                // Заполняем базу данных начальными данными после создания
                val database = provideAppDatabase(context)
                val productDao = database.productDao()
                
                CoroutineScope(Dispatchers.IO).launch {
                    // Проверяем, есть ли уже товары в базе
                    if (productDao.getProductCount() == 0) {
                        prePopulateProducts(productDao)
                    }
                }
            }
        })
        .fallbackToDestructiveMigration()
        .build()
    }
    
    private suspend fun prePopulateProducts(productDao: ProductDao) {
        val products = listOf(
            // Электроника (категория 1)
            Product(
                name = "Смартфон Galaxy S23",
                price = 79999.99,
                description = "Флагманский смартфон с мощным процессором и отличной камерой. Экран 6.1 дюйма, 8 ГБ ОЗУ, 128 ГБ памяти.",
                categoryId = 1,
                imageUrl = "https://fdn2.gsmarena.com/vv/pics/samsung/samsung-galaxy-s23-1.jpg"
            ),
            Product(
                name = "Ноутбук ProBook X",
                price = 129999.0,
                description = "Профессиональный ноутбук для работы и творчества. Intel Core i7, 16GB RAM, 512GB SSD, NVIDIA GeForce RTX 3060.",
                categoryId = 1,
                imageUrl = "https://images.unsplash.com/photo-1517336714731-489689fd1ca4?q=80&w=1452&auto=format&fit=crop"
            ),
            Product(
                name = "Беспроводные наушники SoundMax",
                price = 8990.0,
                description = "Беспроводные наушники с активным шумоподавлением. Время работы до 30 часов, быстрая зарядка, Hi-Res звук.",
                categoryId = 1,
                imageUrl = "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?q=80&w=1470&auto=format&fit=crop"
            ),
            
            // Одежда (категория 2)
            Product(
                name = "Джинсы классические",
                price = 3990.0,
                description = "Классические джинсы прямого кроя. Материал: 98% хлопок, 2% эластан. Комфортная посадка, универсальный цвет.",
                categoryId = 2,
                imageUrl = "https://images.unsplash.com/photo-1542272604-787c3835535d?q=80&w=1974&auto=format&fit=crop"
            ),
            Product(
                name = "Футболка хлопковая",
                price = 1290.0,
                description = "Базовая футболка из 100% хлопка. Прямой крой, круглый вырез, мягкая ткань, комфортная посадка.",
                categoryId = 2,
                imageUrl = "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?q=80&w=1480&auto=format&fit=crop"
            ),
            Product(
                name = "Куртка зимняя",
                price = 11990.0,
                description = "Тёплая зимняя куртка с наполнителем из синтепуха. Капюшон с мехом, множество карманов, водоотталкивающая пропитка.",
                categoryId = 2,
                imageUrl = "https://images.unsplash.com/photo-1548126032-079a0fb0099d?q=80&w=1470&auto=format&fit=crop"
            ),
            
            // Продукты питания (категория 3)
            Product(
                name = "Кофе зерновой Premium",
                price = 990.0,
                description = "Премиальный зерновой кофе средней обжарки. Купаж из арабики и робусты. Вкус с нотками шоколада и орехов.",
                categoryId = 3,
                imageUrl = "https://images.unsplash.com/photo-1497636577773-f1231844b336?q=80&w=1374&auto=format&fit=crop"
            ),
            Product(
                name = "Шоколад горький 70%",
                price = 299.0,
                description = "Горький шоколад с содержанием какао 70%. Изготовлен из отборных какао-бобов. Без консервантов и ароматизаторов.",
                categoryId = 3,
                imageUrl = "https://images.unsplash.com/photo-1548907040-4baa42d10919?q=80&w=1480&auto=format&fit=crop"
            ),
            Product(
                name = "Оливковое масло Extra Virgin",
                price = 750.0,
                description = "Оливковое масло высшего качества Extra Virgin. Первый холодный отжим, кислотность до 0.8%.",
                categoryId = 3,
                imageUrl = "https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5?q=80&w=1336&auto=format&fit=crop"
            ),
            
            // Книги (категория 4)
            Product(
                name = "Мастер и Маргарита",
                price = 690.0,
                description = "Знаменитый роман Михаила Булгакова. Твердый переплет, бумага офсетная, 480 страниц.",
                categoryId = 4,
                imageUrl = "https://images.unsplash.com/photo-1544947950-fa07a98d237f?q=80&w=1374&auto=format&fit=crop"
            ),
            Product(
                name = "1984",
                price = 550.0,
                description = "Культовый роман-антиутопия Джорджа Оруэлла. Книга о тоталитарном обществе и борьбе за свободу мысли.",
                categoryId = 4,
                imageUrl = "https://images.unsplash.com/photo-1541963463532-d68292c34b19?q=80&w=1376&auto=format&fit=crop"
            ),
            Product(
                name = "Чистый код",
                price = 1290.0,
                description = "Книга Роберта Мартина о принципах написания качественного программного кода. Для опытных и начинающих разработчиков.",
                categoryId = 4,
                imageUrl = "https://images.unsplash.com/photo-1532012197267-da84d127e765?q=80&w=1374&auto=format&fit=crop"
            ),
            
            // Спорт и отдых (категория 5)
            Product(
                name = "Мяч футбольный Pro",
                price = 2990.0,
                description = "Профессиональный футбольный мяч. Качественная искусственная кожа, ручная сшивка, размер 5.",
                categoryId = 5,
                imageUrl = "https://images.unsplash.com/photo-1606925797300-0b35e9d1794e?q=80&w=1471&auto=format&fit=crop"
            ),
            Product(
                name = "Коврик для йоги",
                price = 1590.0,
                description = "Нескользящий коврик для йоги и фитнеса. Толщина 6 мм, экологичный материал, долговечный и гипоаллергенный.",
                categoryId = 5,
                imageUrl = "https://images.unsplash.com/photo-1592432678016-e910934bc8d5?q=80&w=1374&auto=format&fit=crop"
            ),
            Product(
                name = "Велосипед горный",
                price = 29990.0,
                description = "Горный велосипед с алюминиевой рамой. 27 скоростей, дисковые тормоза, амортизационная вилка.",
                categoryId = 5,
                imageUrl = "https://images.unsplash.com/photo-1511994298241-608e28f14fde?q=80&w=1470&auto=format&fit=crop"
            )
        )
        
        productDao.insertAll(products)
    }
} 