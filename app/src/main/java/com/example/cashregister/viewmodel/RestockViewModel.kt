package com.example.cashregister.viewmodel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.cashregister.data.ProductRepository
import com.example.cashregister.model.Product

data class RestockUiState(
    val selectedProduct: Product? = null,
    val amountText: String = "", //type String  → can never be null
    val message: String? = null // // type String? → can be null
)

class RestockViewModel: ViewModel(){
    val products: List<Product> = ProductRepository.products

    var uiState by mutableStateOf(RestockUiState())
    private set

    fun onProductSelected(product: Product){
        uiState = uiState.copy(selectedProduct = product)
    }

    fun onAmountChanged(text: String){
        // keep only digits, keep at most first 4 characters → "12a" becomes "12", stops letters, "-", "." and overflow
        val digitsOnly = text.filter { c -> c.isDigit()}.take(4)
        uiState = uiState.copy(amountText = digitsOnly)
    }

    fun onOkClicked(){
        val product = uiState.selectedProduct
        val amount = uiState.amountText.toIntOrNull()

        // rule 1: OK without an item or a quantity → Toast
        if (product == null || amount  == null || amount == 0) {
            // start from the CURRENT state, change only message
            // → selectedProduct and amountText are KEPT
            //On error, use copy. The user made a mistake, so don't wipe out what they already entered. If they picked Hats but forgot the amount, Hats stays selected and they just type the number.
            uiState = uiState.copy(message = "Select a product and enter a quantity")
            return
        }
        // rule 2: add the amount to the existing quantity
        ProductRepository.restock(product.name, amount)
        // start from the BLUEPRINT's defaults, set only message
        // → selectedProduct = null, amountText = "" → everything is RESET
        // confirm what happened
        // On success, use RestockUiState(...). The job is done, so start fresh for the next restock.
        uiState = RestockUiState(message = "Added $amount ${product.name}")
    }

    fun onMessageShown(){
        uiState = uiState.copy(message = null)
    }
}