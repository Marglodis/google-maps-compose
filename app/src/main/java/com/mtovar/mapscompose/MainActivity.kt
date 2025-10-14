package com.mtovar.mapscompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mtovar.mapscompose.presentation.navigation.AppNavigation
import com.mtovar.mapscompose.ui.theme.MapsComposeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MapsComposeTheme {
                AppNavigation()
            }
        }
    }
}
