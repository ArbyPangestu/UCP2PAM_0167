package com.example.ucp2.repositori

import android.app.Application
import com.example.ucp2.BuildConfig
import com.example.ucp2.apiservice.ServiceApiAuth
import com.example.ucp2.apiservice.ServiceApiHewan
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

interface ContainerApp {
    val repositoryAuth: RepositoryAuth
    val repositoryDataHewan: RepositoryDataHewan
}

class DefaultContainerApp : ContainerApp {

    // Alamat backend diambil dari build.gradle.kts
    private val baseurl = BuildConfig.BASE_URL

    // Mencatat request dan response di Logcat
    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val klien = OkHttpClient.Builder()
        .addInterceptor(logging)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseurl)
        .addConverterFactory(
            Json {
                ignoreUnknownKeys = true
                prettyPrint = true
                isLenient = true
            }.asConverterFactory("application/json".toMediaType())
        )
        .client(klien)
        .build()

    private val serviceApiAuth: ServiceApiAuth by lazy {
        retrofit.create(ServiceApiAuth::class.java)
    }

    private val serviceApiHewan: ServiceApiHewan by lazy {
        retrofit.create(ServiceApiHewan::class.java)
    }

    // Satu sesi dipakai bersama agar token bisa dibaca kedua repository
    private val sesiLogin = SesiLogin()

    override val repositoryAuth: RepositoryAuth by lazy {
        JaringanRepositoryAuth(serviceApiAuth, sesiLogin)
    }

    override val repositoryDataHewan: RepositoryDataHewan by lazy {
        JaringanRepositoryDataHewan(serviceApiHewan, sesiLogin)
    }
}

// Class aplikasi, didaftarkan di AndroidManifest
class AplikasiDataHewan : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        this.container = DefaultContainerApp()
    }
}
