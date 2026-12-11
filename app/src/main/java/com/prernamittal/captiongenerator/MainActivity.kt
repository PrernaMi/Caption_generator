package com.example.offlinecaption

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.offlinecaption.app.OfflineCaptionApp
import com.example.offlinecaption.core.navigation.AppNavHost
import com.example.offlinecaption.core.theme.OfflineCaptionTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as OfflineCaptionApp
        val container = app.container

        setContent {
            OfflineCaptionTheme {
                val navController = rememberNavController()
                AppNavHost(
                    navController = navController,
                    container = container
                )
            }
        }
    }
}
