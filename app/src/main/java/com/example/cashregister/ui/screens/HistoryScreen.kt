package com.example.cashregister.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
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

// Stateful: gets the ViewModel
@Composable
fun HistoryScreen(
    onPurchaseClicked: (Int) -> Unit, // navigation: passes the purchase id up
    modifier: Modifier = Modifier,
    viewModel: HistoryViewModel = viewModel() //viewModel(): a library function, it looks at the type,HistoryViewModel, and:the first time, creates one for you, after rotation, or when you come back to a screen that's still in the back stack, returns the same one
) {
    HistoryContent(
        history = viewModel.history,
        onPurchaseClicked = onPurchaseClicked,
        modifier = modifier

    )
}

// Stateless: drawing only
@Composable
fun HistoryContent(
    history: List<Purchase>,
    onPurchaseClicked: (Int) -> Unit, //the event carries data, the purchase id, The screen tells AppNavHost which purchase was tapped, and AppNavHost puts that id into the route.
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().padding(16.dp)) { //Column: the whole screen: title + list (fixed layout), write them directly: Text(...), Button(...)
        Text("History", style = MaterialTheme.typography.headlineMedium)

        if (history.isEmpty()){
            Text("No purchase yet", modifier = Modifier.padding(top = 16.dp))
        } else {
            LazyColumn { // LazyColumn: // the purchases: could be 3 or 300 → must scroll, inside items(list) { ... }
                items(history){purchase ->
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable{onPurchaseClicked(purchase.id)}
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(purchase.productName)
                            Text("${purchase.quantity}")
                            Text("$%.2f".format(purchase.total))
                        }
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HistoryContentPreview(){
    CashRegisterTheme {
        HistoryContent(
            history = listOf(
                Purchase(0, "Pants", 3, 62.97, LocalDateTime.now()),
                Purchase(1, "Hats", 2, 45.10, LocalDateTime.now())
            ),
            onPurchaseClicked = {}
        )
    }
}