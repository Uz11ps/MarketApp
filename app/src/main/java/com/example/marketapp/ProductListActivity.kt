package com.example.marketapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.marketapp.data.AppDatabase
import com.example.marketapp.data.Product
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class ProductListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ProductAdapter

    // Элементы фильтрации
    private lateinit var editTextSearch: EditText
    private lateinit var editTextMinPrice: EditText
    private lateinit var editTextMaxPrice: EditText
    private lateinit var checkBoxShowExpensive: CheckBox
    private lateinit var buttonApplyFilter: Button
    private lateinit var addProductButton: Button

    private val productDao by lazy { AppDatabase.getDatabase(this).productDao() }
    // Будем сохранять полный список товаров для фильтрации
    private var fullProductList: List<Product> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_list)

        // Инициализация RecyclerView и адаптера
        recyclerView = findViewById(R.id.recyclerView)
        adapter = ProductAdapter(emptyList()) { productId ->
            // При клике переходим в детальную страницу
            val intent = Intent(this, ProductDetailsActivity::class.java)
            intent.putExtra("productId", productId)
            startActivity(intent)
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Инициализация элементов фильтрации
        editTextSearch = findViewById(R.id.editTextSearch)
        editTextMinPrice = findViewById(R.id.editTextMinPrice)
        editTextMaxPrice = findViewById(R.id.editTextMaxPrice)
        checkBoxShowExpensive = findViewById(R.id.checkBoxShowExpensive)
        buttonApplyFilter = findViewById(R.id.buttonApplyFilter)
        addProductButton = findViewById(R.id.addProductButton)

        // Обработка нажатия кнопки фильтра
        buttonApplyFilter.setOnClickListener {
            val query = editTextSearch.text.toString().trim().toLowerCase()
            val minPrice = editTextMinPrice.text.toString().toDoubleOrNull() ?: 0.0
            val maxPrice = editTextMaxPrice.text.toString().toDoubleOrNull() ?: Double.MAX_VALUE
            val showExpensiveOnly = checkBoxShowExpensive.isChecked

            val filteredProducts = fullProductList.filter { product ->
                val matchesQuery = product.name.toLowerCase().contains(query)
                val matchesPrice = product.price in minPrice..maxPrice
                val matchesExpensive = if (showExpensiveOnly) product.price > 50.0 else true
                matchesQuery && matchesPrice && matchesExpensive
            }
            adapter.updateProducts(filteredProducts)
        }

        // Обработка кнопки "Добавить товар"
        addProductButton.setOnClickListener {
            val intent = Intent(this, AddProductActivity::class.java)
            startActivity(intent)
        }

        // Подписка на Flow со списком товаров из базы
        lifecycleScope.launch {
            productDao.getAllProducts().collect { products ->
                fullProductList = products
                adapter.updateProducts(products)
            }
        }
    }
}
