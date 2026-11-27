package com.example.cashregister.navigation

//  route is a String name for a screen, like a URL for a web page.

object Routes {
    // const val is a compile-time constant, like Java's static final String.
    const val HOME = "home"
    const val MANAGER = "manager"
    const val HISTORY = "history"
    const val RESTOCK = "restock"

    // Pattern with a placeholder: {purchaseId} gets filled in with a real number
    const val HISTORY_DETAIL = "history/{purchaseId}"

    // Builds a real route: historyDetail(2) → "history/2"
    fun historyDetail(id: Int) = "history/$id"

}


