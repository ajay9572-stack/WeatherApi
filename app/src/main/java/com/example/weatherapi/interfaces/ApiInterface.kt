package com.example.weatherapi.interfaces

import com.example.weatherapi.models.GeocodingResponse
import com.example.weatherapi.models.WeatherResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiInterface {
    @GET("https://geocoding-api.open-meteo.com/v1/search?count=6&language=en&format=json")
    suspend fun search(@Query("name") name: String): GeocodingResponse

    @GET("v1/forecast?current=temperature_2m,relative_humidity_2m,apparent_temperature,is_day,weather_code,wind_speed_10m,wind_direction_10m,surface_pressure&hourly=temperature_2m,precipitation_probability,weather_code,is_day&daily=weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset,uv_index_max,precipitation_probability_max&timezone=auto&timeformat=unixtime&forecast_days=7")
    suspend fun forecast(@Query("latitude") latitude: Double, @Query("longitude") longitude: Double): WeatherResponse
}
