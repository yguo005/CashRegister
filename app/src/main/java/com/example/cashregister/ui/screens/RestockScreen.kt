package com.example.cashregister.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cashregister.data.ProductRepository
import com.example.cashregister.model.Product
import com.example.cashregister.ui.theme.CashRegisterTheme
import com.example.cashregister.viewmodel.RestockViewModel
import androidx.compose.foundation.lazy.items

@Composable
fun RestockScreen( //stateful
    onCancelClicked: () -> Unit, // navigation: decided by AppNavHost
    modifier: Modifier = Modifier,
    viewModel: RestockViewModel = viewModel()
) {
    val state = viewModel.uiState
    val context = LocalContext.current

    LaunchedEffect(state.message) {
        state.message?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            viewModel.onMessageShown()
        }
    }

    RestockContent(
        products = viewModel.products,
        productText = state.selectedProduct?.name ?: "Select a product",
        amountText = state.amountText,
        // viewModel::onOkClicked (with ::): "here is the ViewModel's function; call it when needed".
        // It is not called now, only handed over. Without ::, viewModel.onOkClicked() would run the function immediately,
        // while the screen is being drawn, which is wrong.
        onProductSelected = viewModel::onProductSelected,
        onAmountChanged = viewModel::onAmountChanged,
        onOkClicked = viewModel::onOkClicked,
        onCancelClicked = onCancelClicked,// It has no viewModel::, because Cancel isn't the ViewModel's job. It's navigation
        modifier = modifier
    )
}


@Composable
fun RestockContent( //stateless, drawing only
    products: List<Product>,
    productText: String,
    amountText: String,
    onProductSelected: (Product) -> Unit,
    onAmountChanged: (String) -> Unit,
    onOkClicked: () -> Unit,
    onCancelClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().padding(16.dp)){
        Text("Restock", style = MaterialTheme.typography.headlineMedium)
        Text(productText, style = MaterialTheme.typography.titleMedium)

        // Same list as Home: tap a row to select it
        LazyColumn(modifier = Modifier.weight(1f)){
            items(products){product ->
                ProductRow(product = product, onClicked = {onProductSelected(product)})
            }
        }
        // The box where the user types the quantity to add
        OutlinedTextField(
            value = amountText,  // what the box shows (comes from state)
            onValueChange =  onAmountChanged, // ② what to do when the user types, called this function with the new text on every keystroke
            label = {Text("Quantity to add")},
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), //KeyboardType.Number opens the number keyboard
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            //OutlinedButton: a lighter-looking button, a common choice for Cancel next to a main action.
            OutlinedButton(onClick = onCancelClicked, modifier = Modifier.weight(1f)){
                Text("Cancel")
            }
            Button(onClick = onOkClicked, modifier = Modifier.weight(1f)){
                Text("OK")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RestockContentPreview(){
    CashRegisterTheme {
        RestockContent(
            products = ProductRepository.products,
            productText = "Hats",
            amountText = "10",
            onProductSelected = {}, onAmountChanged = {},
            onOkClicked = {}, onCancelClicked = {}
        )
    }
}
