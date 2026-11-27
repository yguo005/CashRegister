package com.example.cashregister.model

import java.time.LocalDateTime

data class Purchase (
    val id: Int,
    val productName: String,
    val quantity: Int,
    val total: Double,
    val date: LocalDateTime
)
