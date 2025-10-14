package com.mtovar.mapscompose.presentation.screens

import android.Manifest
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.mtovar.mapscompose.data.LocationManager
import com.mtovar.mapscompose.presentation.components.LocationButton
import com.mtovar.mapscompose.presentation.components.ZoomButtons
import kotlinx.coroutines.launch

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun MapScreen() {
    val context = LocalContext.current
    val viewModel: MapViewModel = viewModel {
        MapViewModel(locationManager = LocationManager(context))
    }

    // Solciitar permisos de ubicación
    val locationPermissionState = rememberPermissionState(
        Manifest.permission.ACCESS_FINE_LOCATION
    )

    // Observar la posición de la cámara desde el ViewModel
    val cameraPosition by viewModel.cameraPosition.collectAsState()

    // Solciitar el permiso de ubicción al usuario cuando se carga la pantalla por primera vez
    LaunchedEffect(Unit) {
        if (!locationPermissionState.status.isGranted) {
            locationPermissionState.launchPermissionRequest()
        }
    }

    // Observar la ubicacion del usuario desde el viewmodel
    val userLocation by viewModel.userLocation.collectAsState()


    // Estado de la cámara del mapa que persisita durante recomposiciones
    val cameraPositionState = rememberCameraPositionState {
        position = cameraPosition
    }

    val coroutineScope = rememberCoroutineScope()

    Scaffold { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            // Renderizar GoogleMap
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(mapType = MapType.NORMAL),
                uiSettings = MapUiSettings(zoomControlsEnabled = false),
                onMapClick = { latLng -> {} }
            ) {
                // MOstrar marcador en la ubicación del usuario
                userLocation?.let { location ->
                    Marker(
                        state = MarkerState(position = location),
                        title = "Mi ubicación",
                        snippet = "Lat: ${location.latitude}, Lng: ${location.longitude}"
                    )
                }
            }

            // Botones de control (ubicación + zoom)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                horizontalAlignment = Alignment.End
            ) {
                // Centrar cámara en ubicación del usuario
                LocationButton(onClick = {
                    coroutineScope.launch {
                        viewModel.centerCameraOnUser(
                            cameraPositionState = cameraPositionState,
                            hasPermission = locationPermissionState.status.isGranted
                        )
                    }
                })

                Spacer(modifier = Modifier.height(32.dp))

                ZoomButtons(
                    cameraPositionState = cameraPositionState,
                    modifier = Modifier
                        .align(Alignment.End)
                )
            }
        }
    }
}