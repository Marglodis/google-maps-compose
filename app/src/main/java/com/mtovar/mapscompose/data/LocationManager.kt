package com.mtovar.mapscompose.data

import android.Manifest
import android.content.Context
import androidx.annotation.RequiresPermission
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await

class LocationManager(context: Context) {
    // Cliente que proporciona acceso a los servicios de ubicación de Google Play Services
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    /**
     * Obtiene la ubicación actual del dispositivo.
     * @return LatLng con la ubicación actual o null si falla.
     */
    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    suspend fun getCurrentLocation(): LatLng? {
        val cancellationTokenSource = CancellationTokenSource()

        return try {
            val locationResult = fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationTokenSource.token
            ).await()

            locationResult?.let {
                LatLng(it.latitude, it.longitude)
            }
        } catch (e: SecurityException) {
            //Cancela la solicitud de ubicación
            cancellationTokenSource.cancel()
            // No se tienen permisos de ubicación
            e.printStackTrace()
            null
        } catch (e: Exception) {
            // Error inesperado
            e.printStackTrace()
            null
        }
    }
}

