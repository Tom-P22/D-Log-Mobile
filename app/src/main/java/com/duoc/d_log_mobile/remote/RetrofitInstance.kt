package com.duoc.d_log_mobile.remote

import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {
    private const val URL_OPEN_METEO = "https://api.open-meteo.com/"

    private val cliente = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    // Se crea una sola vez, la primera vez que se usa.
    val openMeteo: OpenMeteoApiService by lazy {
        Retrofit.Builder()
            .baseUrl(URL_OPEN_METEO)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenMeteoApiService::class.java)
    }
}
