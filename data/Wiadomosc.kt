package com.example.chmielowski.data

data class Wiadomosc(
    val id: String = "",
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

