package dev.orbit.launcher

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import dev.orbit.launcher.core.model.FocusProfile
import dev.orbit.launcher.core.model.GestureBinding
import dev.orbit.launcher.core.model.InstalledApp
import dev.orbit.launcher.core.model.LauncherAction
import dev.orbit.launcher.core.model.LauncherSection
import dev.orbit.launcher.core.model.SearchResult
import dev.orbit.launcher.core.model.ThemePreset
import dev.orbit.launcher.feature.backup.BackupScreen
import dev.orbit.launcher.feature.gestures.GestureStudioScreen
import dev.orbit.launcher.feature.home.HomeScreen
import dev.orbit.launcher.feature.plugins.PluginConsoleScreen
import dev.orbit.launcher.feature.privacy.PrivacyDashboardScreen
import dev.orbit.launcher.feature.productivity.ProductivityScreen
import dev.orbit.launcher.feature.search.SearchScreen
import dev.orbit.launcher.feature.settings.SettingsScreen
import dev.orbit.launcher.feature.themes.ThemeStudioScreen
import dev.orbit.launcher.feature.widgets.WidgetsScreen

@Composable
fun OrbitAppRoot(
    uiState: OrbitUiState,
    onQueryChange: (String) -> Unit,
    onRefreshApps: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onThemeChanged: (ThemePreset) -> Unit,
    onGestureChanged: (GestureBinding) -> Unit,
    onToggleFocus: (FocusProfile) -> Unit,
    onExportBackup: () -> Unit,
    onRestoreBackup: (String) -> Unit,
) {
    var selectedSectionName by rememberSaveable { mutableStateOf(LauncherSection.HOME.name) }
    val selectedSection = runCatching { LauncherSection.valueOf(selectedSectionName) }.getOrDefault(LauncherSection.HOME)
    val navigate: (LauncherSection) -> Unit = { selectedSectionName = it.name }

    Scaffold(
        bottomBar = {
            OrbitNavigationBar(
                selectedSection = selectedSection,
                onSelect = navigate,
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.surface,
                            MaterialTheme.colorScheme.background,
                        ),
                    ),
                )
                .padding(padding),
        ) {
            OrbitSectionContent(
                uiState = uiState,
                selectedSection = selectedSection,
                navigate = navigate,
                onQueryChange = onQueryChange,
                onRefreshApps = onRefreshApps,
                onLaunchApp = onLaunchApp,
                onThemeChanged = onThemeChanged,
                onGestureChanged = onGestureChanged,
                onToggleFocus = onToggleFocus,
                onExportBackup = onExportBackup,
                onRestoreBackup = onRestoreBackup,
            )
        }
    }
}

@Composable
private fun OrbitSectionContent(
    uiState: OrbitUiState,
    selectedSection: LauncherSection,
    navigate: (LauncherSection) -> Unit,
    onQueryChange: (String) -> Unit,
    onRefreshApps: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onThemeChanged: (ThemePreset) -> Unit,
    onGestureChanged: (GestureBinding) -> Unit,
    onToggleFocus: (FocusProfile) -> Unit,
    onExportBackup: () -> Unit,
    onRestoreBackup: (String) -> Unit,
) {
    when (selectedSection) {
        LauncherSection.HOME -> HomeScreen(
            apps = uiState.apps,
            predictions = uiState.predictions,
            focusProfile = uiState.activeFocusProfile,
            query = uiState.query,
            onQueryChange = {
                onQueryChange(it)
                navigate(LauncherSection.SEARCH)
            },
            onLaunchApp = onLaunchApp,
            onOpenSection = navigate,
        )
        LauncherSection.SEARCH -> SearchScreen(
            query = uiState.query,
            results = uiState.searchResults,
            onQueryChange = onQueryChange,
            onResultSelected = { result ->
                handleSearchResult(
                    result = result,
                    uiState = uiState,
                    navigate = navigate,
                    onLaunchApp = onLaunchApp,
                    onToggleFocus = onToggleFocus,
                )
            },
        )
        LauncherSection.THEMES -> ThemeStudioScreen(uiState.theme, onThemeChanged)
        LauncherSection.GESTURES -> GestureStudioScreen(uiState.gestures, onGestureChanged)
        LauncherSection.PRODUCTIVITY -> ProductivityScreen(uiState.focusProfiles, uiState.dashboardInsights, onToggleFocus)
        LauncherSection.WIDGETS -> WidgetsScreen()
        LauncherSection.BACKUP -> BackupScreen(uiState.exportedBackup, onExportBackup, onRestoreBackup)
        LauncherSection.PRIVACY -> PrivacyDashboardScreen(uiState.privacyPermissions)
        LauncherSection.PLUGINS -> PluginConsoleScreen(uiState.plugins)
        LauncherSection.SETTINGS -> SettingsScreen(uiState.apps.size, onRefreshApps, navigate)
    }
}

private fun handleSearchResult(
    result: SearchResult,
    uiState: OrbitUiState,
    navigate: (LauncherSection) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onToggleFocus: (FocusProfile) -> Unit,
) {
    when (result) {
        is SearchResult.App -> onLaunchApp(result.app)
        is SearchResult.Setting -> navigate(result.section)
        is SearchResult.Action -> when (val action = result.action) {
            LauncherAction.None -> Unit
            LauncherAction.OpenSearch -> navigate(LauncherSection.SEARCH)
            LauncherAction.OpenSettings -> navigate(LauncherSection.SETTINGS)
            LauncherAction.ToggleFocusMode -> uiState.focusProfiles.firstOrNull()?.let(onToggleFocus)
            is LauncherAction.OpenSection -> navigate(action.section)
            is LauncherAction.LaunchApp -> uiState.apps
                .firstOrNull { it.packageName == action.packageName && it.activityName == action.activityName }
                ?.let(onLaunchApp)
            is LauncherAction.RunRoutine -> navigate(LauncherSection.PRODUCTIVITY)
        }
    }
}

@Composable
private fun OrbitNavigationBar(
    selectedSection: LauncherSection,
    onSelect: (LauncherSection) -> Unit,
) {
    NavigationBar(tonalElevation = 0.dp) {
        navItems.forEach { item ->
            NavigationBarItem(
                selected = selectedSection == item.section,
                onClick = { onSelect(item.section) },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) },
            )
        }
    }
}

private data class NavItem(
    val section: LauncherSection,
    val label: String,
    val icon: ImageVector,
)

private val navItems = listOf(
    NavItem(LauncherSection.HOME, "Home", Icons.Rounded.Home),
    NavItem(LauncherSection.SEARCH, "Search", Icons.Rounded.Search),
    NavItem(LauncherSection.PRODUCTIVITY, "Focus", Icons.Rounded.CenterFocusStrong),
    NavItem(LauncherSection.THEMES, "Themes", Icons.Rounded.Palette),
    NavItem(LauncherSection.SETTINGS, "Settings", Icons.Rounded.Settings),
)
