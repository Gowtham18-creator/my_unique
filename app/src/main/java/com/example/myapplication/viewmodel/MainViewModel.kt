package com.example.myapplication.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.AppDatabase
import com.example.myapplication.data.RainfallRecordEntity
import com.example.myapplication.data.UserPreferencesEntity
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import java.util.Date
import java.util.UUID

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val auth = FirebaseAuth.getInstance()

    private val _currentUser = MutableStateFlow(auth.currentUser)
    val currentUser: StateFlow<com.google.firebase.auth.FirebaseUser?> = _currentUser

    val userPreferences: Flow<UserPreferencesEntity?> = _currentUser.flatMapLatest { user ->
        user?.uid?.let { db.userPreferencesDao().getUserPreferences(it) } ?: flowOf(null)
    }

    val rainfallRecords: Flow<List<RainfallRecordEntity>> = _currentUser.flatMapLatest { user ->
        user?.uid?.let { db.rainfallRecordDao().getRainfallRecords(it) } ?: flowOf(emptyList())
    }

    // Temporary states for Dashboard Tank visualization
    var currentTankLevel = mutableStateOf(0f)
        private set

    fun login(email: String, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                _currentUser.value = auth.currentUser
                onSuccess()
            }
            .addOnFailureListener {
                onError(it.message ?: "Login failed")
            }
    }

    fun register(email: String, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                val uid = it.user?.uid ?: return@addOnSuccessListener
                viewModelScope.launch {
                    db.userPreferencesDao().upsertUserPreferences(
                        UserPreferencesEntity(userId = uid, userName = email.split("@")[0])
                    )
                    _currentUser.value = auth.currentUser
                    onSuccess()
                }
            }
            .addOnFailureListener {
                onError(it.message ?: "Registration failed")
            }
    }

    fun logout() {
        auth.signOut()
        _currentUser.value = null
    }

    fun saveUserPreferences(name: String, area: Float, capacity: Float, type: String) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            db.userPreferencesDao().upsertUserPreferences(
                UserPreferencesEntity(
                    userId = uid,
                    userName = name,
                    roofAreaSqm = area,
                    tankCapacityLiters = capacity,
                    surfaceType = type
                )
            )
        }
    }

    fun addRainfall(amountMm: Float, area: Float, efficiency: Float, capacity: Float) {
        val uid = auth.currentUser?.uid ?: return
        val liters = amountMm * area * efficiency
        viewModelScope.launch {
            db.rainfallRecordDao().insertRainfallRecord(
                RainfallRecordEntity(
                    userId = uid,
                    date = System.currentTimeMillis(),
                    amountMm = amountMm,
                    litersSaved = liters
                )
            )
            // Simple tank update logic (stateless for now, based on session)
            val newLevel = currentTankLevel.value + liters
            currentTankLevel.value = newLevel.coerceAtMost(capacity)
        }
    }
}
