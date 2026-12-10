package com.example.ucp2.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2.modeldata.DataStatus
import com.example.ucp2.repositori.RepositoryDataHewan
import com.example.ucp2.uicontroller.route.DestinasiEdit
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryDataHewan: RepositoryDataHewan
) : ViewModel() {

    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    // Id hewan yang dikirim lewat route
    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiEdit.itemIdArg])

    // true jika status awal hewan sudah terjual, sehingga tidak boleh kembali ke tersedia
    private var statusTerkunci = false

    // Mengisi form dengan data lama
    init {
        viewModelScope.launch {
            try {
                val hewan = repositoryDataHewan.getSatuHewan(idHewan)
                statusTerkunci = hewan.status == DataStatus.TERJUAL
                updateUiState(hewan.toDetailHewan())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateUiState(detailHewan: DetailHewan) {
        uiStateHewan = UIStateHewan(
            detailHewan = detailHewan,
            isEntryValid = validasiInput(detailHewan),
            namaSalah = detailHewan.nama.bukanHuruf(),
            jenisSalah = detailHewan.jenis.bukanHuruf(),
            statusTerkunci = statusTerkunci
        )
    }

    // Sama dengan halaman tambah, ditambah aturan: hewan terjual tidak boleh kembali tersedia
    private fun validasiInput(uiState: DetailHewan = uiStateHewan.detailHewan): Boolean {
        return with(uiState) {
            nama.hanyaHuruf() && jenis.hanyaHuruf() && tanggalLahir.isNotBlank() &&
                    (harga.toIntOrNull() ?: 0) > 0 && status.isNotBlank() &&
                    !(statusTerkunci && status != DataStatus.TERJUAL)
        }
    }

    // Menyimpan perubahan ke API
    suspend fun editSatuHewan() {
        if (validasiInput(uiStateHewan.detailHewan)) {
            try {
                repositoryDataHewan.editSatuHewan(
                    idHewan,
                    uiStateHewan.detailHewan.toDataHewan()
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
