package com.example.myapplication.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserPreferencesDao {
    @Query("SELECT * FROM user_preferences WHERE userId = :userId")
    fun getUserPreferences(userId: String): Flow<UserPreferencesEntity?>

    @Upsert
    suspend fun upsertUserPreferences(preferences: UserPreferencesEntity)
}

@Dao
interface RainfallRecordDao {
    @Query("SELECT * FROM rainfall_records WHERE userId = :userId ORDER BY date DESC")
    fun getRainfallRecords(userId: String): Flow<List<RainfallRecordEntity>>

    @Insert
    suspend fun insertRainfallRecord(record: RainfallRecordEntity)

    @Query("DELETE FROM rainfall_records WHERE userId = :userId")
    suspend fun clearAllRecords(userId: String)
}
