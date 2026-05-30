package com.example.safecity.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // Remplace par ta clé OpenWeatherMap
    const val WEATHER_API_KEY = "a540dba9f7bd0f1501217905a20da7db"

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.openweathermap.org/data/2.5/") // Adresse de base du serve
        .addConverterFactory(GsonConverterFactory.create())  // Gson = traducteur JSON on Kotlin automatique

        .build()

    val weatherApi: WeatherApi = retrofit.create(WeatherApi::class.java)
}
//WeatherResponse.kt : la réponse JSON et  MainActivity.kt on doit le fait l'appel