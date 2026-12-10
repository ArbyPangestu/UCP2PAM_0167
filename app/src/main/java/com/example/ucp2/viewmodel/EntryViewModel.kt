package com.example.ucp2.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.ucp2.modeldata.DataHewan
import com.example.ucp2.modeldata.DataStatus
import com.example.ucp2.repositori.RepositoryDataHewan

class EntryViewModel(private val repositoryDataHewan: RepositoryDataHewan) : ViewModel() {

    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    // Nama dan jenis hanya huruf, semua field wajib diisi, harga harus lebih dari 0
    private fun validasiInput(uiState: DetailHewan = uiStateHewan.detailHewan): Boolean {
        return with(uiState) {
            nama.hanyaHuruf() && jenis.hanyaHuruf() && tanggalLahir.isNotBlank() &&
                    (harga.toIntOrNull() ?: 0) > 0 && status.isNotBlank()
        }
    }

    fun updateUiState(detailHewan: DetailHewan) {
        uiStateHewan = UIStateHewan(
            detailHewan = detailHewan,
            isEntryValid = validasiInput(detailHewan),
            namaSalah = detailHewan.nama.bukanHuruf(),
            jenisSalah = detailHewan.jenis.bukanHuruf()
        )
    }

    // Menyimpan hewan baru ke API
    suspend fun addHewan() {
        if (validasiInput()) {
            try {
                repositoryDataHewan.postDataHewan(uiStateHewan.detailHewan.toDataHewan())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}

// State form hewan, dipakai halaman tambah dan edit
data class UIStateHewan(
    val detailHewan: DetailHewan = DetailHewan(),
    val isEntryValid: Boolean = false,
    val namaSalah: Boolean = false,       // true jika nama berisi selain huruf
    val jenisSalah: Boolean = false,      // true jika jenis berisi selain huruf
    val statusTerkunci: Boolean = false   // true jika hewan sudah terjual (khusus edit)
)

// Isi form, harga berupa String karena berasal dari TextField
data class DetailHewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = DataStatus.TERSEDIA
)

// Pola nama dan jenis: hanya huruf dan spasi
private val POLA_HURUF = Regex("^[A-Za-z ]+$")

// true jika teks terisi dan hanya berisi huruf dan spasi
fun String.hanyaHuruf(): Boolean = isNotBlank() && POLA_HURUF.matches(trim())

// true jika teks sudah diisi tetapi berisi angka atau simbol (untuk pesan error)
fun String.bukanHuruf(): Boolean = isNotBlank() && !hanyaHuruf()

// Konversi isi form menjadi data API
fun DetailHewan.toDataHewan(): DataHewan = DataHewan(
    id = id,
    nama = nama.trim(),
    jenis = jenis.trim(),
    tanggalLahir = tanggalLahir.ifBlank { null },
    harga = harga.toIntOrNull() ?: 0,
    status = status
)

// Konversi data API menjadi isi form
fun DataHewan.toDetailHewan(): DetailHewan = DetailHewan(
    id = id,
    nama = nama,
    jenis = jenis,
    tanggalLahir = tanggalLahir ?: "",
    harga = harga.toString(),
    status = status
)
