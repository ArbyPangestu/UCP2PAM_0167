package com.example.ucp2.modeldata

// Pilihan status hewan, nilainya harus sama dengan ENUM di backend
object DataStatus {
    const val TERSEDIA = "tersedia"
    const val TERJUAL = "terjual"

    val pilihanStatus = listOf(TERSEDIA, TERJUAL)
}
