package com.example.familylocate.ui

import android.annotation.SuppressLint
import android.app.Application
import android.os.Looper
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.familylocate.data.FamilyMember
import com.example.familylocate.data.LocationRepository
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val isSharing: Boolean = false,
    val displayName: String = "Me",
    val statusText: String = "",
    val family: List<FamilyMember> = emptyList()
)

class HomeViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = LocationRepository()
    private val fusedClient = LocationServices.getFusedLocationProviderClient(app)

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var locationCallback: LocationCallback? = null

    init {
        viewModelScope.launch {
            repo.observeFamily().collect { members ->
                _uiState.value = _uiState.value.copy(family = members)
            }
        }
    }

    fun setDisplayName(name: String) {
        _uiState.value = _uiState.value.copy(displayName = name.ifBlank { "Me" })
    }

    @SuppressLint("MissingPermission") // caller must check permission before calling this
    fun startSharing() {
        if (locationCallback != null) return // already sharing

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 15_000L)
            .setMinUpdateIntervalMillis(10_000L)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation ?: return
                repo.shareLocation(_uiState.value.displayName, loc.latitude, loc.longitude)
                _uiState.value = _uiState.value.copy(
                    isSharing = true,
                    statusText = "Sharing live — last updated just now."
                )
            }
        }
        locationCallback = callback
        fusedClient.requestLocationUpdates(request, callback, Looper.getMainLooper())
    }

    fun stopSharing() {
        locationCallback?.let { fusedClient.removeLocationUpdates(it) }
        locationCallback = null
        repo.stopSharing()
        _uiState.value = _uiState.value.copy(isSharing = false, statusText = "Sharing stopped.")
    }

    fun myUid(): String? = repo.myUid
}
