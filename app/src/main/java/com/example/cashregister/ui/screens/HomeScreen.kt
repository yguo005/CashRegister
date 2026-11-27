package com.example.cashregister.ui.screens

import android.content.res.Configuration
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.cashregister.model.Product
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cashregister.data.ProductRepository
import com.example.cashregister.data.ProductRepository.products
import com.example.cashregister.ui.theme.CashRegisterTheme
import com.example.cashregister.viewmodel.HomeViewModel
import kotlin.collections.iterator
import kotlin.io.iterator
import kotlin.text.iterator

// HomeScreen(...) (stateful): The adapter: gets the ViewModel and connects it to the UI
@Composable
fun HomeScreen(
    onManagerClicked: () -> Unit,
    //viewModel  :  HomeViewModel  =  viewModel()
    //// name       type              default value
    //What the viewModel() function does: it asks Android for a HomeViewModel.
    //The first time, it creates one.
    //After rotation, it returns the same one instead of creating a new one. That's why typed quantities survive.
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel() // creates the VM, or reuses it after rotation
) {
    val state = viewModel.uiState // Reads the current state
    val context = LocalContext.current // Toast needs a Context; composables can get one here

    // Show a Toast whenever errorMessage changes to a non-null value
    LaunchedEffect(state.errorMessage) {
        // .let{}: if it's not null, run the block
        state.errorMessage?.let {message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            viewModel.onErrorShown()
        }
    }

    // HomeContent(...) call: Converts state to display text and passes the event functions
    HomeContent(
        products = viewModel.products,
        productText = state.selectedProduct?.name ?: "Select a product",
        quantityText = state.quantityText,
        totalText = "%.2f".format(state.total),
        //viewModel::onBuyClicked, :: is a function reference. It hands over the function itself without calling it, and is the short form of { viewModel.onBuyClicked() }
        onProductSelected = viewModel::onProductSelected,
        onDigitPressed = viewModel::onDigitPressed,
        onBuyClicked = viewModel::onBuyClicked,
        //Why doesn't this go through the ViewModel? navigation is an Android UI thing, and there's no rule or data involved. The ViewModel has nothing to decide
        onManagerClicked = onManagerClicked,
        modifier = modifier
    )
}


//Why "File" and not "Class":
//Compose screens are top-level functions, not classes. A composable is just a function marked @Composable, and it doesn't need to be inside a class
// HomeContent(...): stateless, Pure drawing: texts, list, number pad and Buy, laid out with Column and Row
@Composable
fun HomeContent( // stateless function: Everything comes in through its parameters
    products: List<Product>,
    productText: String,
    quantityText: String,
    totalText: String,
    //(Product) -> Unit: is a function type, which lets you pass a function as an argument. Unit is Kotlin's void. HomeContent doesn't know what happens on a tap. It only calls whatever it was given
    onProductSelected: (Product) -> Unit, // "a function that takes a Product, returns nothing"
    onDigitPressed: (Int) -> Unit,
    //There's only one Buy button, and everything needed to buy (the product and quantity) is already stored in uiState.
    // The screen has nothing extra to add. If the screen passed (product, qty) to Buy, it would need to know about the purchase data, and that's the ViewModel's job.
    onBuyClicked: () -> Unit, // "a function that takes nothing, returns nothing"
    onManagerClicked: () -> Unit,
    // modifier   :   Modifier   =   Modifier
    //// name        type           default value
    //Why have it? It lets the caller decide how this screen sits inside its parent. In 3h, MainActivity will call:
    // Rule of thumb: use lowercase modifier on the outermost composable of your function, and uppercase Modifier on everything inside it.
    modifier: Modifier = Modifier
) {
    // Ask Android: is the screen currently landscape?
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    if (isLandscape){
        // LANDSCAPE: two halves side by side
        Row( //Row with two Column(Modifier.weight(1f)) splits the width 50/50
            modifier = modifier.fillMaxSize().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Left half: texts + list
            Column(modifier = Modifier.weight(1f)) {
                HomeHeader(productText, quantityText, totalText)
                ProductList(products, onProductSelected, modifier = Modifier.weight(1f))
            }
            // Right half: number pad + buttons, pushed to the bottom
            Column(// verticalArrangement = Arrangement.Bottom with fillMaxHeight() makes the right half full height and pushes the pad and buttons to the bottom
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.Bottom
            ) {
                NumberPad(onDigitPressed)
                BuyManagerButtons(onBuyClicked, onManagerClicked)
            }
        }
    } else {
        // PORTRAIT: everything stacked, the same as before
        //Lowercase modifier goes on whichever container is outermost in each branch
        Column(modifier= modifier.fillMaxSize().padding(16.dp)) {
            HomeHeader(productText, quantityText, totalText)
            ProductList(products, onProductSelected, modifier = Modifier.weight(1f))
            NumberPad(onDigitPressed)
            BuyManagerButtons(onBuyClicked, onManagerClicked)
        }
    }
}

@Composable
private fun HomeHeader(productText: String, quantityText: String, totalText: String){
    Column {
        // 3c: the three texts
        Text(text = productText, style = MaterialTheme.typography.headlineSmall)
        //Modifier: This Row is your own internal piece, not the caller's, so it starts from an empty modifier.
        // fillMaxWidth() makes the Row as wide as the Column
        // Arrangement.SpaceBetween: pushes the first child to the left edge, the last child to the right edge, and puts the leftover space between them
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween){
            // $quantityText is string templates: Kotlin inserts the variable's value into the string
            Text(text = "Qty: $quantityText")
            Text(text = "Total: $totalText")
        }
    }

}

// The scrollable product list
@Composable
private fun ProductList(
    product: List<Product>,
    onProductSelected: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    // 3d: the product list
    // LazyColumn is a scrollable vertical list. It works like a Column, with two differences:
    //• Lazy: it only creates the rows that are visible on screen. With 1,000 products it would build about 10 rows, not 1,000. A plain Column builds every child at once.
    //• Scrollable: scrolling is built in.
    // LazyColumn: is a function, just like HomeContent, and it declares its own modifier: Modifier = Modifier parameter.
    LazyColumn(modifier = modifier) {
        // items(products) { product ->
        ////    ^^^^^^^^    ^^^^^^^
        ////    the list, defined at the top of HomeContent;   lambda parameter: one Product at a time, this line *creates* the name "product" that only exists inside {}
        items(products) { product ->
            ProductRow(product = product, onClicked = {onProductSelected(product)})
        }
    }
}

// The digit buttons
@Composable
private fun NumberPad(onDigitPressed: (Int) -> Unit){
    val rows = listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9), listOf(0))
    Column{
        // 3e: the number pad
        for (row in rows){
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)){
                for (digit in row) {
                    Button(onClick = {onDigitPressed(digit)}, modifier = Modifier.weight(1f)){
                        Text("$digit")
                    }
                }
            }
        }
    }
}

// Buy + Manager
@Composable
private fun BuyManagerButtons(onBuyClicked: () -> Unit, onManagerClicked: () -> Unit){
    // 3f: the Buy button + Manager button
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)){
        Button(onClick = onBuyClicked, modifier = Modifier.weight(1f)) {
            Text("Buy")
        }
        Button(onClick = onManagerClicked, modifier = Modifier.weight(1f)){
            Text("Manager")
        }

    }
}

@Preview(showBackground = true)
@Composable
fun HomeContentPreview(){
    CashRegisterTheme {
        HomeContent(
            products = ProductRepository.products,
            productText = "Pants",
            quantityText = "3",
            totalText = "62.97",
            onProductSelected = {},
            onDigitPressed = {},
            onBuyClicked = {},
            onManagerClicked = {}
        )

    }
}

@Preview(
    name = "Landscape",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=landscape"
)
@Composable
fun HomeContentLandscapePreview(){
    CashRegisterTheme {
        HomeContent(
            products = ProductRepository.products,
            productText = "Pants",
            quantityText = "3",
            totalText = "62.97",
            onProductSelected = {}, onDigitPressed = {}, onBuyClicked = {}, onManagerClicked = {}
        )
    }
}