package com.reynoteja.cajaherramientas.data

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(logging)
        // Algunos hosts (genderize/agify) requieren un User-Agent para no rechazar la petición
        .addInterceptor { chain ->
            val req = chain.request().newBuilder()
                .header("User-Agent", "CajaDeHerramientas/1.0 (Android)")
                .build()
            chain.proceed(req)
        }
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    val api: ApiService by lazy {
        Retrofit.Builder()
            // Base URL obligatoria; las llamadas usan URLs absolutas.
            .baseUrl("https://pokeapi.co/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
