package com.example.ucp2.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2.modeldata.DataHewan
import com.example.ucp2.repositori.RepositoryDataHewan
import com.example.ucp2.uicontroller.route.DestinasiDetail
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Status tampilan halaman detail
sealed interface StatusUIDetail {
    data class Success(val satuHewan: DataHewan) : StatusUIDetail
    object Error : StatusUIDetail
    object Loading : StatusUIDetail
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryDataHewan: RepositoryDataHewan
) : ViewModel() {

    // Id hewan yang dikirim lewat route
    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiDetail.itemIdArg])

    var statusUIDetail: StatusUIDetail by mutableStateOf(StatusUIDetail.Loading)
        private set

    init {
        getSatuHewan()
    }

    // Mengambil detail hewan dari API
    fun getSatuHewan() {
        viewModelScope.launch {
            statusUIDetail = StatusUIDetail.Loading
            statusUIDetail = try {
                StatusUIDetail.Success(satuHewan = repositoryDataHewan.getSatuHewan(idHewan))
            } catch (e: IOException) {
                StatusUIDetail.Error
            } catch (e: HttpException) {
                StatusUIDetail.Error
            } catch (e: Exception) {
                StatusUIDetail.Error
            }
        }
    }

    // Menghapus hewan
    suspend fun hapusSatuHewan() {
        try {
            repositoryDataHewan.hapusSatuHewan(idHewan)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
