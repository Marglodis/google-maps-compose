package com.mtovar.mapscompose.presentation.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.CameraPositionState
import com.mtovar.mapscompose.data.LocationManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


class MapViewModel(
    private val locationManager: LocationManager? = null
) : ViewModel() {

    // Posición inicial: Santiago de Chile
    private val defaultLocation = LatLng(-33.4500, -70.6600)

    // Estado mutable de la cámara
    private val _cameraPosition =
        MutableStateFlow(CameraPosition.fromLatLngZoom(defaultLocation, 10f))

    // Estado público inmutable
    val cameraPosition: StateFlow<CameraPosition> = _cameraPosition.asStateFlow()

    // Estado para la ubicación del usuario
    private val _userLocation = MutableStateFlow<LatLng?>(null)
    val userLocation: StateFlow<LatLng?> = _userLocation.asStateFlow()

    /**
     * Centra la cámara en la ubicación actual del usuario.
     * Si no se puede obtener, usa la ubicación por defecto.
     */
    @Suppress("MissingPermission")
    fun centerCameraOnUser(cameraPositionState: CameraPositionState, hasPermission: Boolean) {
        viewModelScope.launch {
            val location = if (hasPermission)
                locationManager?.getCurrentLocation() ?: defaultLocation
            else defaultLocation

            // Actualizar el estado de la ubicación del usuario para mstrar el marcador
            _userLocation.value = location

            // Animar la cámara de ubicación
            cameraPositionState.animate(
                update = CameraUpdateFactory.newLatLngZoom(location, 15f),
                durationMs = 1500
            )

        }
    }
}