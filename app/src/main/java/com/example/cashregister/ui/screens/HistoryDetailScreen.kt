package com.example.cashregister.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cashregister.model.Purchase
import com.example.cashregister.ui.theme.CashRegisterTheme
import com.example.cashregister.viewmodel.HistoryViewModel
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

// Stateful
@Composable
fun HistoryDetailScreen(// Used by:AppNavHost (the real app); Data comes from: ViewModel → Repository
    purchaseId: Int,
    onBackClicked: ()-> Unit,
    modifier: Modifier = Modifier,
    viewModel: HistoryViewModel = viewModel()
) {
    HistoryDetailContent(
        purchase = viewModel.getPurchase(purchaseId),
        onBackClicked = onBackClicked,
        modifier = modifier
    )
}

// Stateless, → just draws what you give it → shows Pants with a date
@Composable
fun HistoryDetailContent(// Used by: HistoryDetailScreen and the Preview; Data comes from: its parameters
    purchase: Purchase?, //purchase: Purchase? is nullable, because getPurchase returns null if no purchase has that id
    onBackClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Purchase Details", style = MaterialTheme.typography.headlineMedium)

        if (purchase == null){
            Text("Purchase not found")
        } else {
            Text("Product: ${purchase.productName}")
            Text("Quantity: ${purchase.quantity}")
            Text("Total: $%.2f".format(purchase.total))
            Text("Date: ${purchase.date.format(dateFormatter)}")
        }
        Button(onClick = onBackClicked, modifier = Modifier.fillMaxWidth()){
            Text("Back")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HistoryDetailContentPreview(){
    CashRegisterTheme {
        HistoryDetailContent(
            purchase = Purchase(0, "Pants", 3, 62.97, LocalDateTime.now()),
            onBackClicked = {}
        )
    }
}