package com.example.cashregister.viewmodel
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.cashregister.data.ProductRepository
import com.example.cashregister.model.Product
import androidx.compose.runtime.getValue

//HomeUiState: describes what the screen looks like:
//Every field has a default, so HomeUiState() is a clean, empty screen. You'll use that to reset after Buy.
data class HomeUiState(
    //the ? means it can be null
    val selectedProduct: Product? = null, //null = nothing selected yet
    val quantityText: String = "",
    val total: Double = 0.0,
    val errorMessage: String? = null
)

// HomeViewModel: a class that owns uiState and is the only one allowed to change it
// : ViewModel(): the class extends Android's ViewModel. That base class is what makes it survive screen rotation.
class HomeViewModel: ViewModel(){
    // The repository's list itself, not a copy. Restock changes show up automatically.
    val products: List<Product> = ProductRepository.products

    // uiState: a variable holding one HomeUiState object: the current values
    // mutableStateOf: Compose redraws whenever uiState is replaced
    // private set: screens can read uiState but only the ViewModel can change it

        // var uiState by mutableStateOf(HomeUiState())   // 2. The current object
        //  ^^^^^^^                   ^^^^^^^^^^^^^
        //  variable name             creates an object from the blueprint
    var uiState by mutableStateOf(HomeUiState()) //by mutableStateOf(...) means that reading or writing uiState goes through a Compose state holder.
        private set //private set is the same idea as _products / products split in the repository, written in one line.

    fun onProductSelected(product: Product){
        //.copy(...): makes a new HomeUiState with only those two fields changed. replace the state rather than editing it.
        uiState = uiState.copy(
            selectedProduct = product,
            total = computeTotal(product, uiState.quantityText)
        )
    }

    fun onDigitPressed(digit: Int){
        val newText = uiState.quantityText + digit // "1" + 2 → "12"
        if (newText.length > 4) return // stops Int overflow
        val qty = newText.toInt()
        val product = uiState.selectedProduct

        if (product != null && qty > product.quantity){
            showError("Only ${product.quantity} ${product.name} in stock")
            return
        }
        uiState = uiState.copy(quantityText = newText, total = computeTotal(product, newText))
    }

    // When the user taps Buy, the button doesn't say "buy 3 Pants". It only says "Buy was tapped".
    // The quantity was typed earlier, one digit at a time, so onBuyClicked has to look up what was typed.
    // That is stored in uiState.quantityText.
    fun onBuyClicked(){ //// no parameters
        val product = uiState.selectedProduct
        val qty = uiState.quantityText.toIntOrNull()

        if (product == null || qty == null || qty ==0){
            showError("Select a product and a quantity")
            return
        }

        // Why not just product.quantity: product is the copy saved in uiState when the user tapped it.
        // If stock changed after that, for example through a Restock in Step 6, the copy would be out of date.
        // products is the repository's live list, so looking it up there gives the current stock.
        val stock = products.find{p -> p.name == product.name} // ① find the matching product
            ?.quantity // ② take its quantity, if found
            ?: 0 // ③ otherwise use 0
        if (qty > stock) {
            showError("Only $stock ${product.name} in stock")
            return
        }
        ProductRepository.buy(product.name, qty) // new quantity = old – purchased
        uiState = HomeUiState() // reset UI for a new purchase
    }

    fun onErrorShown(){
        uiState = uiState.copy(errorMessage = null)
    }

    private fun showError(message: String){
        uiState = uiState.copy(errorMessage = message)
    }

    // Total = amount * item price
    private fun computeTotal(product: Product?, qtyText: String): Double {
        val qty = qtyText.toIntOrNull()?: return 0.0
        return (product?.price // ① price if a product is selected, otherwise null
            ?: 0.0 // ② if null, use 0.0
                ) * qty
    }



}



