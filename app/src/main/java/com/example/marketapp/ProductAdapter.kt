package com.example.marketapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.marketapp.data.Product

class ProductAdapter(
    private var products: List<Product>,
    private val onItemClick: (Int) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view, onItemClick)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = products[position]
        holder.bind(product)
    }

    override fun getItemCount(): Int = products.size

    fun updateProducts(newProducts: List<Product>) {
        products = newProducts
        notifyDataSetChanged()
    }

    class ProductViewHolder(itemView: View, private val onItemClick: (Int) -> Unit)
        : RecyclerView.ViewHolder(itemView) {

        private val productImage: ImageView = itemView.findViewById(R.id.productImage)
        private val productName: TextView = itemView.findViewById(R.id.productName)
        private val productPrice: TextView = itemView.findViewById(R.id.productPrice)
        private val productDescription: TextView = itemView.findViewById(R.id.productDescription)
        private var currentProductId: Int? = null

        init {
            itemView.setOnClickListener {
                currentProductId?.let { id ->
                    onItemClick(id)
                }
            }
        }

        fun bind(product: Product) {
            currentProductId = product.id
            productName.text = product.name
            productPrice.text = "Цена: ${product.price} ₽"
            productDescription.text = product.description

            if (product.localImageRes != null) {
                productImage.setImageResource(product.localImageRes)
            } else {
                productImage.setImageResource(R.drawable.placeholder_image)
            }
        }
    }
}
