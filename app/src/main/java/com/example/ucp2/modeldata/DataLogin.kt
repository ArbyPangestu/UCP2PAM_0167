package com.example.ucp2.modeldata

import kotlinx.serialization.Serializable

// Data yang dikirim saat login
@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

// Response login berhasil: { message, token, user }
@Serializable
data class LoginResponse(
    val message: String,
    val token: String = "",
    val user: DataUser? = null
)

// Data yang dikirim saat registrasi
@Serializable
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

// Response registrasi berhasil: { message, data }
@Serializable
data class RegisterResponse(
    val message: String,
    val data: DataUser? = null
)

// Data user
@Serializable
data class DataUser(
    val id: String,
    val username: String
)

// Response error dari backend: { message } atau { errors: [ { msg } ] }
@Serializable
data class PesanError(
    val message: String = "",
    val errors: List<DetailError> = listOf()
)

// Satu pesan error validasi dari backend
@Serializable
data class DetailError(
    val msg: String = ""
)
