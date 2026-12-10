package com.example.ucp2.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Data hewan, sesuai tabel Hewan di backend
@Serializable
data class DataHewan(
    val id: Int = 0,                    // 0 = data baru (tidak ikut dikirim)
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir")        // nama kolom di backend
    val tanggalLahir: String? = null,   // format yyyy-MM-dd
    val harga: Int,
    val status: String                  // tersedia / terjual
)

// Response daftar hewan: { success, message, data: [...] }
@Serializable
data class ResponseListHewan(
    val success: Boolean,
    val message: String,
    val data: List<DataHewan>
)

// Response satu hewan: { success, message, data: {...} }
@Serializable
data class ResponseSatuHewan(
    val success: Boolean,
    val message: String,
    val data: DataHewan
)
