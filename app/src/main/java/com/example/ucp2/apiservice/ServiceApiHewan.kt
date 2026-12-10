package com.example.ucp2.apiservice

import com.example.ucp2.modeldata.DataHewan
import com.example.ucp2.modeldata.ResponseListHewan
import com.example.ucp2.modeldata.ResponseSatuHewan
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Endpoint katalog hewan, semua wajib membawa token di header Authorization
interface ServiceApiHewan {

    // Ambil semua hewan
    @GET("hewan")
    suspend fun getHewan(
        @Header("Authorization") token: String
    ): ResponseListHewan

    // Tambah hewan
    @POST("hewan")
    suspend fun postHewan(
        @Header("Authorization") token: String,
        @Body dataHewan: DataHewan
    ): Response<Void>

    // Ambil satu hewan
    @GET("hewan/{id}")
    suspend fun getSatuHewan(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): ResponseSatuHewan

    // Ubah hewan
    @PUT("hewan/{id}")
    suspend fun editSatuHewan(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body dataHewan: DataHewan
    ): Response<Void>

    // Hapus hewan
    @DELETE("hewan/{id}")
    suspend fun hapusSatuHewan(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<Void>
}
