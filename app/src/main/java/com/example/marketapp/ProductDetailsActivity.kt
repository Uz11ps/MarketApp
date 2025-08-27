package com.example.marketapp

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.marketapp.data.AppDatabase
import com.example.marketapp.data.Product
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProductDetailsActivity : AppCompatActivity() {

    private lateinit var imageProduct: ImageView
    private lateinit var tvDetailName: TextView
    private lateinit var tvDetailPrice: TextView
    private lateinit var tvDetailDescription: TextView
    private lateinit var buttonBuy: Button

    private val productDao by lazy { AppDatabase.getDatabase(this).productDao() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Убедитесь, что файл разметки называется activity_product_detail.xml
        setContentView(R.layout.activity_product_detail)

        imageProduct = findViewById(R.id.imageProduct)
        tvDetailName = findViewById(R.id.tvDetailName)
        tvDetailPrice = findViewById(R.id.tvDetailPrice)
        tvDetailDescription = findViewById(R.id.tvDetailDescription)
        buttonBuy = findViewById(R.id.buttonBuy)

        val productId = intent.getIntExtra("productId", -1)
        if (productId != -1) {
            CoroutineScope(Dispatchers.IO).launch {
                val product = productDao.getProductById(productId)
                withContext(Dispatchers.Main) {
                    product?.let { bindProduct(it) }
                }
            }
        }

        buttonBuy.setOnClickListener {
            // Реализуйте логику покупки, например, показ Toast
        }
    }

    private fun bindProduct(product: Product) {
        tvDetailName.text = product.name
        tvDetailPrice.text = "Цена: ${product.price} ₽"
        tvDetailDescription.text = product.description

        // Если задан локальный ресурс, отображаем его, иначе показываем placeholder
        if (product.localImageRes != null) {
            imageProduct.setImageResource(product.localImageRes)
        } else {
            imageProduct.setImageResource(R.drawable.placeholder_image)
        }
    }
}
