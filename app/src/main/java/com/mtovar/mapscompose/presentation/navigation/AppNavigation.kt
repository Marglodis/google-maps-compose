package com.mtovar.mapscompose.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHost
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mtovar.mapscompose.presentation.screens.MapScreen
import kotlinx.serialization.Serializable

@Serializable
object Map

@Composable
fun AppNavigation(){
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Map) {
        composable<Map> {
            MapScreen()
        }

    }
}