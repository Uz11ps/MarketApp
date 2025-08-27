package com.example.marketapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.marketapp.data.Product
import com.example.marketapp.data.AppDatabase

class AddProductActivity : AppCompatActivity() {

    private lateinit var nameEditText: EditText
    private lateinit var priceEditText: EditText
    private lateinit var descriptionEditText: EditText
    private lateinit var addButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_product)

        nameEditText = findViewById(R.id.nameEditText)
        priceEditText = findViewById(R.id.priceEditText)
        descriptionEditText = findViewById(R.id.descriptionEditText)
        addButton = findViewById(R.id.addButton)

        addButton.setOnClickListener {
            val name = nameEditText.text.toString()
            val priceText = priceEditText.text.toString()
            val description = descriptionEditText.text.toString()

            if (name.isNotEmpty() && priceText.isNotEmpty() && description.isNotEmpty()) {
                val price = priceText.toDoubleOrNull() ?: 0.0

                val product = Product(
                    name = name,
                    price = price,
                    description = description,
                    categoryId = 1,
                    localImageRes = null,
                    imageUrl = ""
                )

                val productDao = AppDatabase.getDatabase(applicationContext).productDao()
                
                CoroutineScope(Dispatchers.IO).launch {
                    productDao.insert(product)
                    withContext(Dispatchers.Main) {
                        // После добавления товара возвращаемся в список товаров
                        val intent = Intent(this@AddProductActivity, ProductListActivity::class.java)
                        startActivity(intent)
                        finish()
                    }
                }
            }
        }
    }
}
