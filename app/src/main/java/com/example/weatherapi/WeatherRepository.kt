package com.example.weatherapi

import com.example.weatherapi.interfaces.ApiInterface
import com.example.weatherapi.models.Place
import com.example.weatherapi.models.SavedWeather
import com.example.weatherapi.models.validate
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class WeatherRepository {
    private val api = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .client(OkHttpClient.Builder().callTimeout(20, TimeUnit.SECONDS).build())
        .addConverterFactory(GsonConverterFactory.create())
        .build().create(ApiInterface::class.java)

    suspend fun search(query: String): List<Place> = api.search(query).results.orEmpty()
        .filter { it.name.isNotBlank() && it.latitude in -90.0..90.0 && it.longitude in -180.0..180.0 }

    suspend fun load(place: Place): SavedWeather {
        val weather = api.forecast(place.latitude, place.longitude)
        weather.validate()
        return SavedWeather(place, weather, System.currentTimeMillis())
    }
}
