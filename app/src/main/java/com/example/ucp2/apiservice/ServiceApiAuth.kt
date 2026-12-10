package com.example.ucp2.apiservice

import com.example.ucp2.modeldata.LoginRequest
import com.example.ucp2.modeldata.LoginResponse
import com.example.ucp2.modeldata.RegisterRequest
import com.example.ucp2.modeldata.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

// Endpoint autentikasi
interface ServiceApiAuth {

    // Login, menghasilkan token JWT
    @POST("auth/login")
    suspend fun login(@Body loginRequest: LoginRequest): Response<LoginResponse>

    // Registrasi akun baru
    @POST("auth/register")
    suspend fun register(@Body registerRequest: RegisterRequest): Response<RegisterResponse>
}
