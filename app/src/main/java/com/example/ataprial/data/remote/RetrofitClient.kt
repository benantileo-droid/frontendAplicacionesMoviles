package com.example.ataprial.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private const val HOST = "10.0.2.2"

    private val client = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor())
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private fun crearRetrofit(puerto: Int): Retrofit {

        return Retrofit.Builder()
            .baseUrl("http://$HOST:$puerto/")
            .client(client)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
    }

    val usuarios = crearRetrofit(8081)

    val granjas = crearRetrofit(8082)

    val galpones = crearRetrofit(8083)

    val medicion = crearRetrofit(8084)
}