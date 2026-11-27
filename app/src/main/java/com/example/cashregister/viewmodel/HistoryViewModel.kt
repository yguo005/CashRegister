package com.example.cashregister.viewmodel

import androidx.lifecycle.ViewModel
import com.example.cashregister.data.ProductRepository
import com.example.cashregister.model.Purchase

class HistoryViewModel: ViewModel(){
    // The repository's live list: new purchases from Home appear automatically
    val history: List<Purchase> = ProductRepository.history

    // screens talk only to their ViewModel, never to the repository directly
    fun getPurchase(id: Int): Purchase? = ProductRepository.getPurchase(id)
}