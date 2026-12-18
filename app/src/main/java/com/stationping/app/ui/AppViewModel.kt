package com.stationping.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.stationping.app.data.*
import com.stationping.app.journey.Destination
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {
    val store = AppStore(application)
    val preferences = store.preferences.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Preferences())
    val destinations = MutableStateFlow<List<Destination>>(emptyList())
    val databaseError = MutableStateFlow("")
    init {
        viewModelScope.launch {
            runCatching { Destinations(application).load() }
                .onSuccess { destinations.value = it }
                .onFailure { databaseError.value = "Station list unavailable. Enter coordinates to continue." }
        }
    }
    fun save(settings: Preferences) { viewModelScope.launch { store.save(settings) } }
}
