package dev.orbit.launcher

import dev.orbit.launcher.core.model.DashboardInsight
import dev.orbit.launcher.core.model.FocusProfile
import dev.orbit.launcher.core.model.GestureBinding
import dev.orbit.launcher.core.model.InstalledApp
import dev.orbit.launcher.core.model.LauncherPlugin
import dev.orbit.launcher.core.model.PrivacyPermissionState
import dev.orbit.launcher.core.model.ScoredApp
import dev.orbit.launcher.core.model.SearchResult
import dev.orbit.launcher.core.model.ThemePreset

data class OrbitUiState(
    val apps: List<InstalledApp> = emptyList(),
    val predictions: List<ScoredApp> = emptyList(),
    val query: String = "",
    val searchResults: List<SearchResult> = emptyList(),
    val theme: ThemePreset = ThemePreset.Default,
    val gestures: List<GestureBinding> = emptyList(),
    val focusProfiles: List<FocusProfile> = emptyList(),
    val privacyPermissions: List<PrivacyPermissionState> = emptyList(),
    val plugins: List<LauncherPlugin> = emptyList(),
    val dashboardInsights: List<DashboardInsight> = emptyList(),
    val exportedBackup: String? = null,
    val isRefreshing: Boolean = false,
) {
    val activeFocusProfile: FocusProfile? = focusProfiles.firstOrNull { it.enabled }
}
