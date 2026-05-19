package com.jalsanchay.tracker.network

import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    @SerializedName("main") val main: Main,
    @SerializedName("rain") val rain: Rain? = null,
    @SerializedName("name") val name: String
)

data class Main(
    @SerializedName("temp") val temp: Float
)

data class Rain(
    @SerializedName("1h") val oneHour: Float? = null,
    @SerializedName("3h") val threeHour: Float? = null
)

data class AirPollutionResponse(
    @SerializedName("list") val list: List<PollutionData>
)

data class PollutionData(
    @SerializedName("main") val main: PollutionMain
)

data class PollutionMain(
    @SerializedName("aqi") val aqi: Int
)
