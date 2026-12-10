package com.example.ucp2.repositori

import com.example.ucp2.apiservice.ServiceApiHewan
import com.example.ucp2.modeldata.DataHewan
import retrofit2.Response

interface RepositoryDataHewan {
    suspend fun getDataHewan(): List<DataHewan>
    suspend fun postDataHewan(dataHewan: DataHewan): Response<Void>
    suspend fun getSatuHewan(id: Int): DataHewan
    suspend fun editSatuHewan(id: Int, dataHewan: DataHewan): Response<Void>
    suspend fun hapusSatuHewan(id: Int): Response<Void>
}

class JaringanRepositoryDataHewan(
    private val serviceApiHewan: ServiceApiHewan,
    private val sesiLogin: SesiLogin
) : RepositoryDataHewan {

    // Format header token: "Bearer <token>"
    private fun tokenBearer(): String = "Bearer ${sesiLogin.token}"

    override suspend fun getDataHewan(): List<DataHewan> =
        serviceApiHewan.getHewan(tokenBearer()).data

    override suspend fun postDataHewan(dataHewan: DataHewan): Response<Void> =
        serviceApiHewan.postHewan(tokenBearer(), dataHewan)

    override suspend fun getSatuHewan(id: Int): DataHewan =
        serviceApiHewan.getSatuHewan(tokenBearer(), id).data

    override suspend fun editSatuHewan(id: Int, dataHewan: DataHewan): Response<Void> =
        serviceApiHewan.editSatuHewan(tokenBearer(), id, dataHewan)

    override suspend fun hapusSatuHewan(id: Int): Response<Void> =
        serviceApiHewan.hapusSatuHewan(tokenBearer(), id)
}
