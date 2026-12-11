package com.prernamittal.captiongenerator.features.editor

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.prernamittal.captiongenerator.app.OfflineCaptionApp
import com.prernamittal.captiongenerator.core.theme.OfflineCaptionTheme

/**
 * Activity for the Main Video Editor.
 *
 * Hosts the Jetpack Compose EditorScreen with Media3 ExoPlayer 9:16 vertical video player,
 * horizontal styling cards (Font Selection, Color Selection), and the Generate Captions action button.
 */
class EditorActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val projectId = intent.getStringExtra(EXTRA_PROJECT_ID).orEmpty()
        val appContainer = (application as OfflineCaptionApp).container
        val viewModel: EditorViewModel = ViewModelProvider(
            this,
            EditorViewModel.provideFactory(projectId, appContainer.projectRepository)
        )[EditorViewModel::class.java]

        setContent {
            OfflineCaptionTheme {
                EditorScreen(
                    viewModel = viewModel,
                    onBack = { finish() },
                    onNavigateToFontSelection = { /* Can launch font selection activity or sheet */ },
                    onNavigateToColorSelection = { /* Can launch color selection activity or sheet */ },
                    onNavigateToAnimations = { /* Can launch animation selection */ },
                    onNavigateToExport = { /* Can launch export screen */ },
                    onGenerateCaptions = { /* Can launch generation progress */ }
                )
            }
        }
    }

    companion object {
        const val EXTRA_PROJECT_ID = "com.prernamittal.captiongenerator.EXTRA_PROJECT_ID"

        fun start(context: Context, projectId: String) {
            val intent = Intent(context, EditorActivity::class.java).apply {
                putExtra(EXTRA_PROJECT_ID, projectId)
            }
            context.startActivity(intent)
        }
    }
}
