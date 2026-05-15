package com.example.myapplication.model

import java.util.Date

data class RainfallRecord(
    val id: String,
    val date: Date,
    val amountMm: Float,
    val litersSaved: Float
)

data class UserSettings(
    val roofAreaSqm: Float = 0f,
    val tankCapacityLiters: Float = 0f,
    val collectionEfficiency: Float = 0.8f
)
