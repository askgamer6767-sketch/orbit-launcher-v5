package dev.orbit.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import dev.orbit.launcher.core.ui.theme.OrbitTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: OrbitViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            OrbitTheme(themePreset = uiState.theme) {
                OrbitAppRoot(
                    uiState = uiState,
                    onQueryChange = viewModel::onQueryChanged,
                    onRefreshApps = viewModel::refreshApps,
                    onLaunchApp = viewModel::launchApp,
                    onThemeChanged = viewModel::saveTheme,
                    onGestureChanged = viewModel::saveGestureBinding,
                    onToggleFocus = viewModel::toggleFocusProfile,
                    onExportBackup = viewModel::exportBackup,
                    onRestoreBackup = viewModel::restoreBackup,
                )
            }
        }
    }
}
