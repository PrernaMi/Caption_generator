package com.prernamittal.captiongenerator

import com.prernamittal.captiongenerator.core.review.ReviewPrompter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.prernamittal.captiongenerator.app.OfflineCaptionApp
import com.prernamittal.captiongenerator.core.navigation.AppNavHost
import com.prernamittal.captiongenerator.core.theme.OfflineCaptionTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as OfflineCaptionApp
        val container = app.container

        // A fresh start counts as one open; coming back after a rotation does not
        if (savedInstanceState == null && ReviewPrompter.shouldAsk(ReviewPrompter.recordOpen(this))) {
            // Wait until the home screen is on, so the rating dialog does not cover a blank window
            window.decorView.postDelayed({ ReviewPrompter.ask(this) }, REVIEW_DELAY_MS)
        }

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

    private companion object {
        const val REVIEW_DELAY_MS = 1500L
    }
}
