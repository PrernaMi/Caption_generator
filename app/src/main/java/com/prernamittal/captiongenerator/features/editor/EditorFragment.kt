package com.prernamittal.captiongenerator.features.editor

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.prernamittal.captiongenerator.app.OfflineCaptionApp
import com.prernamittal.captiongenerator.core.theme.OfflineCaptionTheme

/**
 * Fragment implementation for the Main Video Editor Screen.
 *
 * Can be embedded within any host Activity or NavHostFragment.
 */
class EditorFragment : Fragment() {

    private lateinit var viewModel: EditorViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val projectId = arguments?.getString(ARG_PROJECT_ID).orEmpty()
        val appContainer = (requireActivity().application as OfflineCaptionApp).container
        viewModel = ViewModelProvider(
            this,
            EditorViewModel.provideFactory(projectId, appContainer.projectRepository)
        )[EditorViewModel::class.java]
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                OfflineCaptionTheme {
                    EditorScreen(
                        viewModel = viewModel,
                        onBack = { requireActivity().onBackPressedDispatcher.onBackPressed() },
                        onNavigateToFontSelection = { /* open font selector */ },
                        onNavigateToColorSelection = { /* open color selector */ },
                        onNavigateToAnimations = { /* open animations */ },
                        onNavigateToExport = { /* open export */ },
                        onGenerateCaptions = { /* open generation progress */ }
                    )
                }
            }
        }
    }

    companion object {
        const val ARG_PROJECT_ID = "arg_project_id"

        fun newInstance(projectId: String): EditorFragment {
            return EditorFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PROJECT_ID, projectId)
                }
            }
        }
    }
}
