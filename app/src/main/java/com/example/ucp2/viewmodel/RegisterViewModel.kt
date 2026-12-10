package com.example.ucp2.viewmodel

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.ucp2.R
import com.example.ucp2.modeldata.PesanError
import com.example.ucp2.repositori.RepositoryAuth
import kotlinx.serialization.json.Json
import java.io.IOException

// Status proses registrasi
sealed interface StatusRegister {
    object Idle : StatusRegister
    object Loading : StatusRegister
    object Success : StatusRegister

    // pesanServer: pesan dari backend, pesanRes: pesan cadangan dari strings.xml
    data class Error(
        val pesanServer: String? = null,
        @StringRes val pesanRes: Int = R.string.register_gagal
    ) : StatusRegister
}

class RegisterViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    var uiStateRegister by mutableStateOf(UIStateRegister())
        private set

    var statusRegister: StatusRegister by mutableStateOf(StatusRegister.Idle)
        private set

    // Semua field wajib diisi, aturan detail divalidasi oleh backend
    private fun validasiInput(uiState: DetailRegister = uiStateRegister.detailRegister): Boolean {
        return with(uiState) {
            username.isNotBlank() && email.isNotBlank() && password.isNotBlank()
        }
    }

    fun updateUiState(detailRegister: DetailRegister) {
        uiStateRegister = UIStateRegister(
            detailRegister = detailRegister,
            isEntryValid = validasiInput(detailRegister)
        )
    }

    // Mengembalikan true jika registrasi berhasil
    suspend fun register(): Boolean {
        if (!validasiInput()) return false

        statusRegister = StatusRegister.Loading
        statusRegister = try {
            val respon = repositoryAuth.register(
                username = uiStateRegister.detailRegister.username.trim(),
                email = uiStateRegister.detailRegister.email.trim(),
                password = uiStateRegister.detailRegister.password
            )
            if (respon.isSuccessful) {
                StatusRegister.Success
            } else {
                StatusRegister.Error(pesanServer = ambilPesanError(respon.errorBody()?.string()))
            }
        } catch (e: IOException) {
            StatusRegister.Error(pesanRes = R.string.server_tidak_terhubung)
        } catch (e: Exception) {
            StatusRegister.Error(pesanRes = R.string.terjadi_kesalahan)
        }
        return statusRegister is StatusRegister.Success
    }

    // Mengambil pesan error dari backend, baik dari "message" maupun dari daftar "errors"
    private fun ambilPesanError(errorBody: String?): String? {
        if (errorBody.isNullOrBlank()) return null
        return try {
            val pesan = Json { ignoreUnknownKeys = true }
                .decodeFromString(PesanError.serializer(), errorBody)
            when {
                pesan.message.isNotBlank() -> pesan.message
                pesan.errors.isNotEmpty() -> pesan.errors.first().msg
                else -> null
            }
        } catch (e: Exception) {
            null
        }
    }
}

data class UIStateRegister(
    val detailRegister: DetailRegister = DetailRegister(),
    val isEntryValid: Boolean = false
)

data class DetailRegister(
    val username: String = "",
    val email: String = "",
    val password: String = ""
)
