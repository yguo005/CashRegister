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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.cashregister.ui.theme.CashRegisterTheme

//No ViewModel. This screen has nothing to remember and no rules, just two buttons.
@Composable
fun ManagerScreen(
    onHistoryClicked: ()-> Unit,
    onRestockClicked:() -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        //puts 16 dp between items and centres the group vertically.
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        //centres each child horizontally. Here that mainly affects the title, because the buttons already fill the width.
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Manager Panel", style = MaterialTheme.typography.headlineMedium)
        Button(onClick = onHistoryClicked, modifier = Modifier.fillMaxWidth()){
            Text("History")
        }
        Button(onClick = onRestockClicked, modifier = Modifier.fillMaxWidth()){
            Text("Restock")
        }

    }
}

@Preview(showBackground = true)
@Composable
fun ManagerScreenPreview(){
    CashRegisterTheme {
        ManagerScreen(onHistoryClicked = {}, onRestockClicked = {})
    }
}