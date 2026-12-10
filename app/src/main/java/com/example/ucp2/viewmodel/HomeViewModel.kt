package com.example.ucp2.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2.modeldata.DataHewan
import com.example.ucp2.repositori.RepositoryDataHewan
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Status tampilan halaman home
sealed interface StatusUiHewan {
    data class Success(val hewan: List<DataHewan> = listOf()) : StatusUiHewan
    object Error : StatusUiHewan
    object Loading : StatusUiHewan
}

class HomeViewModel(private val repositoryDataHewan: RepositoryDataHewan) : ViewModel() {

    var listHewan: StatusUiHewan by mutableStateOf(StatusUiHewan.Loading)
        private set

    // Kata kunci pencarian
    var kataCari by mutableStateOf("")
        private set

    // Daftar hewan yang sudah disaring berdasarkan nama atau jenis
    val hasilPencarian: List<DataHewan>
        get() {
            val status = listHewan
            return if (status is StatusUiHewan.Success) {
                status.hewan.filter {
                    it.nama.contains(kataCari, ignoreCase = true) ||
                            it.jenis.contains(kataCari, ignoreCase = true)
                }
            } else {
                listOf()
            }
        }

    init {
        loadHewan()
    }

    fun updateKataCari(kata: String) {
        kataCari = kata
    }

    // Mengambil data hewan dari API
    fun loadHewan() {
        viewModelScope.launch {
            listHewan = StatusUiHewan.Loading
            listHewan = try {
                StatusUiHewan.Success(repositoryDataHewan.getDataHewan())
            } catch (e: IOException) {
                StatusUiHewan.Error
            } catch (e: HttpException) {
                StatusUiHewan.Error
            } catch (e: Exception) {
                StatusUiHewan.Error
            }
        }
    }
}
