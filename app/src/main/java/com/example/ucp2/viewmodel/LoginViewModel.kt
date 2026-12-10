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

// Status proses login
sealed interface StatusLogin {
    object Idle : StatusLogin
    object Loading : StatusLogin
    object Success : StatusLogin

    // pesanServer: pesan dari backend, pesanRes: pesan cadangan dari strings.xml
    data class Error(
        val pesanServer: String? = null,
        @StringRes val pesanRes: Int = R.string.login_gagal
    ) : StatusLogin
}

class LoginViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    var uiStateLogin by mutableStateOf(UIStateLogin())
        private set

    var statusLogin: StatusLogin by mutableStateOf(StatusLogin.Idle)
        private set

    // Email dan password wajib diisi
    private fun validasiInput(uiState: DetailLogin = uiStateLogin.detailLogin): Boolean {
        return with(uiState) {
            email.isNotBlank() && password.isNotBlank()
        }
    }

    fun updateUiState(detailLogin: DetailLogin) {
        uiStateLogin =
            UIStateLogin(detailLogin = detailLogin, isEntryValid = validasiInput(detailLogin))
    }

    // Mengembalikan true jika login berhasil
    suspend fun login(): Boolean {
        if (!validasiInput()) return false

        statusLogin = StatusLogin.Loading
        statusLogin = try {
            val respon = repositoryAuth.login(
                email = uiStateLogin.detailLogin.email.trim(),
                password = uiStateLogin.detailLogin.password
            )
            if (respon.isSuccessful) {
                StatusLogin.Success
            } else {
                StatusLogin.Error(pesanServer = ambilPesanError(respon.errorBody()?.string()))
            }
        } catch (e: IOException) {
            StatusLogin.Error(pesanRes = R.string.server_tidak_terhubung)
        } catch (e: Exception) {
            StatusLogin.Error(pesanRes = R.string.terjadi_kesalahan)
        }
        return statusLogin is StatusLogin.Success
    }

    // Mengambil isi "message" dari response error backend
    private fun ambilPesanError(errorBody: String?): String? {
        if (errorBody.isNullOrBlank()) return null
        return try {
            Json { ignoreUnknownKeys = true }
                .decodeFromString(PesanError.serializer(), errorBody)
                .message
                .ifBlank { null }
        } catch (e: Exception) {
            null
        }
    }
}

data class UIStateLogin(
    val detailLogin: DetailLogin = DetailLogin(),
    val isEntryValid: Boolean = false
)

data class DetailLogin(
    val email: String = "",
    val password: String = ""
)
