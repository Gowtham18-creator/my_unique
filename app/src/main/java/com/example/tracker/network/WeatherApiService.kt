package com.jalsanchay.tracker.network

import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {
    @GET("weather")
    suspend fun getCurrentWeather(
        @Query("lat") lat: Double = 12.9716,
        @Query("lon") lon: Double = 77.5946,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric"
    ): WeatherResponse

    @GET("air_pollution")
    suspend fun getAirPollution(
        @Query("lat") lat: Double = 12.9716,
        @Query("lon") lon: Double = 77.5946,
        @Query("appid") apiKey: String
    ): AirPollutionResponse
}
