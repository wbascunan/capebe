package com.example.capebe.data.api

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitPasajero {

    // 10.0.2.2 conecta el emulador con el backend de la mac.
    private const val BASE_URL = "https://capebe-pasajeros.onrender.com/"

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val cliente = OkHttpClient.Builder()
        .addInterceptor(logging)
        // Render gratis puede tardar hasta ~1 min en despertar.
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    val api: PasajeroApi by lazy {
        Retrofit.Builder()
            .baseUrl(ApiConfig.PASAJEROS)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PasajeroApi::class.java)
    }
}
