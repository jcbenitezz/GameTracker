package com.example.gametracker.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Crea una sola vez el cliente de Retrofit

import okhttp3.OkHttpClient

// Crea una sola vez el cliente de Retrofit
object RetrofitClient {

    // Añade el User-Agent a todas las peticiones

    //Hay que personalizar el OkHttpClient para que no rechace la conexión
    private val cliente = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val peticion = chain.request().newBuilder()
                //Identificamos la conexión para que no sea rechazada
                .header("User-Agent", "GameTracker/1.0")
                .build()
            chain.proceed(peticion)
        }
        .build()

    val api: CheapSharkApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://www.cheapshark.com/api/1.0/")
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CheapSharkApi::class.java)
    }
}
