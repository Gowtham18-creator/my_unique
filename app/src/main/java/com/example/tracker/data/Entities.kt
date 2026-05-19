package com.jalsanchay.tracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_preferences")
data class UserPreferencesEntity(
    @PrimaryKey val userId: String, // Firebase UID
    val userName: String = "User",
    val roofAreaSqm: Float = 0f,
    val tankCapacityLiters: Float = 0f,
    val surfaceType: String = "RCC"
)

@Entity(tableName = "rainfall_records")
data class RainfallRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val date: Long,
    val amountMm: Float,
    val litersSaved: Float,
    val roofAreaSqm: Float = 0f,
    val tankCapacityLiters: Float = 0f,
    val surfaceType: String = "RCC"
)
