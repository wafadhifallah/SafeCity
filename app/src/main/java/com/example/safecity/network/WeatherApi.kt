package com.example.safecity.network

import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApi {

    @GET("weather")
    // @GET bech na9ra les donnes
    suspend fun getWeather(
        // suspend = doit être dans une coroutine
        @Query("lat") lat: Double, // Ajoute ?lat=36.8065 dans l'URl
        @Query("lon") lon: Double, // Ajoute &lon=10.1815
        @Query("appid") apiKey: String, // La clé secrète OpenWeatherMap
        @Query("units") units: String = "metric",
        @Query("lang") lang: String = "fr"
    ): WeatherResponse
    // Gson convertit le JSON reçu en WeatherResponse
}