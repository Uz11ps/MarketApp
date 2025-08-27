package com.example.marketapp.data.db

import com.example.marketapp.data.Category
import org.jdbi.v3.sqlobject.customizer.Bind
import org.jdbi.v3.sqlobject.customizer.BindBean
import org.jdbi.v3.sqlobject.statement.GetGeneratedKeys
import org.jdbi.v3.sqlobject.statement.SqlQuery
import org.jdbi.v3.sqlobject.statement.SqlUpdate

/**
 * Интерфейс для работы с категориями товаров в PostgreSQL
 */
interface PostgresCategoryDao {
    
    @SqlQuery("SELECT * FROM categories ORDER BY id")
    fun getAllCategories(): List<Category>
    
    @SqlQuery("SELECT * FROM categories WHERE id = :id")
    fun getCategoryById(@Bind("id") id: Int): Category?
    
    @SqlQuery("SELECT * FROM categories WHERE name = :name")
    fun getCategoryByName(@Bind("name") name: String): Category?
    
    @SqlUpdate("""
        INSERT INTO categories (name, description, icon_url)
        VALUES (:name, :description, :iconUrl)
    """)
    @GetGeneratedKeys
    fun insertCategory(
        @Bind("name") name: String,
        @Bind("description") description: String?,
        @Bind("iconUrl") iconUrl: String?
    ): Int
    
    @SqlUpdate("""
        INSERT INTO categories (name, description, icon_url)
        VALUES (:c.name, :c.description, :c.iconUrl)
    """)
    @GetGeneratedKeys
    fun insertCategoryFromObject(@BindBean("c") category: Category): Int
    
    @SqlUpdate("""
        UPDATE categories
        SET name = :c.name, description = :c.description, icon_url = :c.iconUrl
        WHERE id = :c.id
    """)
    fun updateCategory(@BindBean("c") category: Category): Int
    
    @SqlUpdate("DELETE FROM categories WHERE id = :id")
    fun deleteCategory(@Bind("id") id: Int): Int
    
    @SqlQuery("SELECT COUNT(*) FROM categories")
    fun getCategoryCount(): Int
    
    @SqlUpdate("""
        CREATE TABLE IF NOT EXISTS categories (
            id SERIAL PRIMARY KEY,
            name VARCHAR(255) NOT NULL UNIQUE,
            description TEXT,
            icon_url TEXT
        )
    """)
    fun createTableIfNotExists()
    
    @SqlUpdate("""
        INSERT INTO categories (name, description, icon_url)
        VALUES
        ('Электроника', 'Смартфоны, ноутбуки, аудиотехника и другие электронные устройства', 'https://img.icons8.com/fluency/48/000000/smartphone-tablet.png'),
        ('Одежда', 'Мужская, женская и детская одежда всех стилей и размеров', 'https://img.icons8.com/fluency/48/000000/t-shirt.png'),
        ('Продукты', 'Продукты питания, напитки, бакалея и деликатесы', 'https://img.icons8.com/fluency/48/000000/vegetables-basket.png'),
        ('Книги', 'Художественная литература, учебники, комиксы и книги всех жанров', 'https://img.icons8.com/fluency/48/000000/book.png'),
        ('Спорт', 'Спортивный инвентарь, одежда и аксессуары для активного образа жизни', 'https://img.icons8.com/fluency/48/000000/exercise.png')
    """)
    fun populateWithSampleData()
} 