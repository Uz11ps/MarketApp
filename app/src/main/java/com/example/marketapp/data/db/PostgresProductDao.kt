package com.example.marketapp.data.db

import com.example.marketapp.data.model.Product
import org.jdbi.v3.sqlobject.customizer.Bind
import org.jdbi.v3.sqlobject.customizer.BindBean
import org.jdbi.v3.sqlobject.statement.GetGeneratedKeys
import org.jdbi.v3.sqlobject.statement.SqlQuery
import org.jdbi.v3.sqlobject.statement.SqlUpdate

/**
 * Интерфейс для работы с товарами в PostgreSQL
 * Используется отдельная модель Product из пакета model
 */
interface PostgresProductDao {
    
    @SqlQuery("SELECT * FROM products ORDER BY id")
    fun getAllProducts(): List<Product>
    
    @SqlQuery("SELECT * FROM products WHERE id = :id")
    fun getProductById(@Bind("id") id: Int): Product?
    
    @SqlQuery("SELECT * FROM products WHERE category_id = :categoryId")
    fun getProductsByCategory(@Bind("categoryId") categoryId: Int): List<Product>
    
    @SqlUpdate("""
        INSERT INTO products (name, price, description, category_id, image_url)
        VALUES (:name, :price, :description, :categoryId, :imageUrl)
    """)
    @GetGeneratedKeys
    fun insertProduct(
        @Bind("name") name: String,
        @Bind("price") price: Double,
        @Bind("description") description: String,
        @Bind("categoryId") categoryId: Int,
        @Bind("imageUrl") imageUrl: String
    ): Int
    
    @SqlUpdate("""
        INSERT INTO products (name, price, description, category_id, image_url)
        VALUES (:p.name, :p.price, :p.description, :p.categoryId, :p.imageUrl)
    """)
    @GetGeneratedKeys
    fun insertProductFromObject(@BindBean("p") product: Product): Int
    
    @SqlUpdate("""
        UPDATE products
        SET name = :p.name, price = :p.price, description = :p.description,
        category_id = :p.categoryId, image_url = :p.imageUrl
        WHERE id = :p.id
    """)
    fun updateProduct(@BindBean("p") product: Product): Int
    
    @SqlUpdate("DELETE FROM products WHERE id = :id")
    fun deleteProduct(@Bind("id") id: Int): Int
    
    @SqlQuery("SELECT COUNT(*) FROM products")
    fun getProductCount(): Int
    
    @SqlUpdate("""
        CREATE TABLE IF NOT EXISTS products (
            id SERIAL PRIMARY KEY,
            name VARCHAR(255) NOT NULL,
            price NUMERIC(10, 2) NOT NULL,
            description TEXT,
            category_id INTEGER NOT NULL,
            image_url TEXT
        )
    """)
    fun createTableIfNotExists(): Unit
    
    @SqlUpdate("""
        INSERT INTO products (name, price, description, category_id, image_url)
        VALUES
        ('Смартфон Galaxy S23', 79999.99, 'Флагманский смартфон с мощным процессором и отличной камерой', 1, 'https://fdn2.gsmarena.com/vv/pics/samsung/samsung-galaxy-s23-1.jpg'),
        ('Ноутбук ProBook X', 129999.0, 'Профессиональный ноутбук для работы и творчества', 1, 'https://images.unsplash.com/photo-1517336714731-489689fd1ca4?q=80&w=1452&auto=format&fit=crop'),
        ('Беспроводные наушники SoundMax', 8990.0, 'Беспроводные наушники с активным шумоподавлением', 1, 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?q=80&w=1470&auto=format&fit=crop'),
        ('Джинсы классические', 3990.0, 'Классические джинсы прямого кроя', 2, 'https://images.unsplash.com/photo-1542272604-787c3835535d?q=80&w=1974&auto=format&fit=crop'),
        ('Футболка хлопковая', 1290.0, 'Базовая футболка из 100% хлопка', 2, 'https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?q=80&w=1480&auto=format&fit=crop'),
        ('Куртка зимняя', 11990.0, 'Тёплая зимняя куртка с наполнителем из синтепуха', 2, 'https://images.unsplash.com/photo-1548126032-079a0fb0099d?q=80&w=1470&auto=format&fit=crop'),
        ('Кофе зерновой Premium', 990.0, 'Премиальный зерновой кофе средней обжарки', 3, 'https://images.unsplash.com/photo-1497636577773-f1231844b336?q=80&w=1374&auto=format&fit=crop'),
        ('Шоколад горький 70%', 299.0, 'Горький шоколад с содержанием какао 70%', 3, 'https://images.unsplash.com/photo-1548907040-4baa42d10919?q=80&w=1480&auto=format&fit=crop'),
        ('Оливковое масло Extra Virgin', 750.0, 'Оливковое масло высшего качества Extra Virgin', 3, 'https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5?q=80&w=1336&auto=format&fit=crop'),
        ('Мастер и Маргарита', 690.0, 'Знаменитый роман Михаила Булгакова', 4, 'https://images.unsplash.com/photo-1544947950-fa07a98d237f?q=80&w=1374&auto=format&fit=crop'),
        ('1984', 550.0, 'Культовый роман-антиутопия Джорджа Оруэлла', 4, 'https://images.unsplash.com/photo-1541963463532-d68292c34b19?q=80&w=1376&auto=format&fit=crop'),
        ('Чистый код', 1290.0, 'Книга Роберта Мартина о принципах написания качественного программного кода', 4, 'https://images.unsplash.com/photo-1532012197267-da84d127e765?q=80&w=1374&auto=format&fit=crop'),
        ('Мяч футбольный Pro', 2990.0, 'Профессиональный футбольный мяч', 5, 'https://images.unsplash.com/photo-1606925797300-0b35e9d1794e?q=80&w=1471&auto=format&fit=crop'),
        ('Коврик для йоги', 1590.0, 'Нескользящий коврик для йоги и фитнеса', 5, 'https://images.unsplash.com/photo-1592432678016-e910934bc8d5?q=80&w=1374&auto=format&fit=crop'),
        ('Велосипед горный', 29990.0, 'Горный велосипед с алюминиевой рамой', 5, 'https://images.unsplash.com/photo-1511994298241-608e28f14fde?q=80&w=1470&auto=format&fit=crop')
    """)
    fun populateWithSampleData(): Unit
} 