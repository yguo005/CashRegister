package com.example.cashregister.model

// var quantity: change it in place (product.quantity -= 3). Compose won't notice the change, so the screen won't redraw
// val quantity: it can't be changed, replace the whole product (products[i] = product.copy(quantity = 17)). The list sees a new item, and Compose redraws
data class Product(
    val name: String,
    val quantity: Int,
    val price: Double
)
