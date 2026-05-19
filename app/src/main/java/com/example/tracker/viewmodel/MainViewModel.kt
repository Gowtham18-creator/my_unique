package com.jalsanchay.tracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jalsanchay.tracker.data.AppDatabase
import com.jalsanchay.tracker.data.RainfallRecordEntity
import com.jalsanchay.tracker.data.UserPreferencesEntity
import com.jalsanchay.tracker.network.RetrofitClient
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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

    // API States
    private val _aqi = MutableStateFlow<Int?>(null)
    val aqi: StateFlow<Int?> = _aqi

    private val _rainfallToday = MutableStateFlow<Float?>(null)
    val rainfallToday: StateFlow<Float?> = _rainfallToday

    // State for Dashboard Tank visualization
    val currentTankLevel: StateFlow<Float> = rainfallRecords.map { records ->
        records.sumOf { it.litersSaved.toDouble() }.toFloat()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0f)

    init {
        fetchWeatherData()
    }

    private fun fetchWeatherData() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                try {
                    val weather = RetrofitClient.weatherApi.getCurrentWeather(apiKey = RetrofitClient.API_KEY)
                    _rainfallToday.value = weather.rain?.oneHour ?: weather.rain?.threeHour
                    
                    val pollution = RetrofitClient.weatherApi.getAirPollution(apiKey = RetrofitClient.API_KEY)
                    _aqi.value = pollution.list.firstOrNull()?.main?.aqi
                } catch (e: Exception) {
                    _rainfallToday.value = null
                    _aqi.value = null
                }
            }
        }
    }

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
        viewModelScope.launch(Dispatchers.IO) {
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

    fun addRainfall(amountMm: Float, area: Float, efficiency: Float, capacity: Float, surfaceType: String = "RCC") {
        val uid = auth.currentUser?.uid ?: return
        val liters = amountMm * area * efficiency
        viewModelScope.launch(Dispatchers.IO) {
            db.rainfallRecordDao().insertRainfallRecord(
                RainfallRecordEntity(
                    userId = uid,
                    date = System.currentTimeMillis(),
                    amountMm = amountMm,
                    litersSaved = liters,
                    roofAreaSqm = area,
                    tankCapacityLiters = capacity,
                    surfaceType = surfaceType
                )
            )
        }
    }
}
