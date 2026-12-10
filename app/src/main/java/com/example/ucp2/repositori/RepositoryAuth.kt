package com.example.ucp2.repositori

import com.example.ucp2.apiservice.ServiceApiAuth
import com.example.ucp2.modeldata.LoginRequest
import com.example.ucp2.modeldata.LoginResponse
import com.example.ucp2.modeldata.RegisterRequest
import com.example.ucp2.modeldata.RegisterResponse
import retrofit2.Response

interface RepositoryAuth {
    suspend fun login(email: String, password: String): Response<LoginResponse>
    suspend fun register(username: String, email: String, password: String): Response<RegisterResponse>
}

class JaringanRepositoryAuth(
    private val serviceApiAuth: ServiceApiAuth,
    private val sesiLogin: SesiLogin
) : RepositoryAuth {

    override suspend fun login(email: String, password: String): Response<LoginResponse> {
        val respon = serviceApiAuth.login(LoginRequest(email = email, password = password))

        // Simpan token jika login berhasil
        if (respon.isSuccessful) {
            sesiLogin.token = respon.body()?.token ?: ""
        }
        return respon
    }

    override suspend fun register(
        username: String,
        email: String,
        password: String
    ): Response<RegisterResponse> =
        serviceApiAuth.register(
            RegisterRequest(username = username, email = email, password = password)
        )
}
