package com.example.cashregister.data
import androidx.compose.runtime.mutableStateListOf
import com.example.cashregister.model.Product
import com.example.cashregister.model.Purchase
import java.time.LocalDateTime

//object：makes a singleton: Kotlin creates exactly one instance for the whole app. Home, Restock and History will all use the same ProductRepository, which is how Restock's changes show up on Home.
object ProductRepository {
    // mutableStateListOf: it can change and compose notices the change
    // _products: is private, so only the Repository can change it
    private val _products = mutableStateListOf(
        Product("Pants", 20, 20.99),
        Product ("Jackets", 15, 100.99),
        Product ("Hats", 25, 22.55),
        Product("Socks", 75, 11.85)
    )
    // products: typed as a plain List, so other code can read it but can't call .add() or .remove() on it.
    val products: List<Product> = _products

    private val _history = mutableStateListOf<Purchase>()
    val history: List<Purchase> = _history

    // var: it goes up by one after each purchase
    private var nextId = 0

    fun restock(productName: String, amount: Int){
        //Where is the product in the list?
        //  returns the index of the first match, or -1 if nothing matches.
        val index = _products.indexOfFirst { old -> old.name == productName }

        // What if it isn't there?
        if (index == -1) return

        // What does the product look like right now?
        val old = _products[index]

        //  What should it look like, and how do I put it back?
        // Build the new version with .copy(), changing only the quantity: .copy() keeps every field except the ones you name, so the name and price stay the same.
        _products[index] = old.copy(quantity = old.quantity + amount)
    }

    fun buy(productName: String, amount: Int){
        // find the product
        val index = _products.indexOfFirst { old -> old.name == productName }
        if (index == -1) return
        val old = _products[index]

        // replace it with quantity - amount
        _products[index] = old.copy(quantity = old.quantity - amount)

        // add a Purchase to _history:
        //      id          = nextId++
        //      productName = product.name
        //      quantity    = amount
        //      total       = amount * product.price
        //      date        = LocalDateTime.now()
        val purchase = Purchase(
            id = nextId++,
            productName = old.name,
            quantity = amount,
            total = amount * old.price,
            date = LocalDateTime.now()
        )
        _history.add(purchase)
    }

    // find the purchase in _history whose id matches
    // return type has a ? because a purchase with that id might not exist
    // _history.find { purchase -> purchase.id == id }
    ////              ^^^^^^^^    ^^^^^^^^^^^^^^^^^^
    ////              parameter   body: true or false for that one item
    fun getPurchase(id: Int): Purchase? = _history.find {purchase -> purchase.id == id}


}