package dev.orbit.launcher

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.orbit.launcher.core.domain.AppRepository
import dev.orbit.launcher.core.domain.BackupRepository
import dev.orbit.launcher.core.domain.GestureActionRepository
import dev.orbit.launcher.core.domain.PluginRegistry
import dev.orbit.launcher.core.domain.PredictionEngine
import dev.orbit.launcher.core.domain.PrivacyRepository
import dev.orbit.launcher.core.domain.ProductivityRepository
import dev.orbit.launcher.core.domain.SearchRepository
import dev.orbit.launcher.core.domain.ThemeRepository
import dev.orbit.launcher.core.model.DashboardInsight
import dev.orbit.launcher.core.model.FocusProfile
import dev.orbit.launcher.core.model.GestureBinding
import dev.orbit.launcher.core.model.InstalledApp
import dev.orbit.launcher.core.model.LauncherPlugin
import dev.orbit.launcher.core.model.PredictionContext
import dev.orbit.launcher.core.model.PrivacyPermissionState
import dev.orbit.launcher.core.model.ScoredApp
import dev.orbit.launcher.core.model.SearchResult
import dev.orbit.launcher.core.model.ThemePreset
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class OrbitViewModel @Inject constructor(
    private val appRepository: AppRepository,
    private val searchRepository: SearchRepository,
    private val predictionEngine: PredictionEngine,
    private val themeRepository: ThemeRepository,
    private val gestureRepository: GestureActionRepository,
    private val productivityRepository: ProductivityRepository,
    private val privacyRepository: PrivacyRepository,
    private val backupRepository: BackupRepository,
    private val pluginRegistry: PluginRegistry,
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val exportedBackup = MutableStateFlow<String?>(null)
    private val refreshing = MutableStateFlow(false)

    private val apps = appRepository.observeInstalledApps()
        .catch { emit(emptyList()) }

    private val searchResults = query
        .debounce(80)
        .flatMapLatest { currentQuery ->
            searchRepository.search(currentQuery).catch { emit(emptyList()) }
        }

    private data class SmartSlice(
        val apps: List<InstalledApp>,
        val query: String,
        val results: List<SearchResult>,
        val focusProfiles: List<FocusProfile>,
        val predictions: List<ScoredApp>,
        val insights: List<DashboardInsight>,
    )

    private val smartSlice = combine(
        apps,
        query,
        searchResults,
        productivityRepository.observeFocusProfiles().catch { emit(emptyList()) },
    ) { apps, query, results, profiles ->
        val activeProfile = profiles.firstOrNull { it.enabled }
        val predictions = predictionEngine.predict(
            apps = apps,
            context = PredictionContext(
                nowEpochMillis = System.currentTimeMillis(),
                activeFocusProfile = activeProfile,
                maxResults = 8,
            ),
        )
        SmartSlice(
            apps = apps,
            query = query,
            results = results,
            focusProfiles = profiles,
            predictions = predictions,
            insights = buildInsights(apps, activeProfile, predictions),
        )
    }

    private data class SurfaceSlice(
        val theme: ThemePreset,
        val gestures: List<GestureBinding>,
        val permissions: List<PrivacyPermissionState>,
        val plugins: List<LauncherPlugin>,
    )

    private data class RuntimeSlice(
        val exportedBackup: String?,
        val isRefreshing: Boolean,
    )

    private val surfaceSlice = combine(
        themeRepository.observeTheme().catch { emit(ThemePreset.Default) },
        gestureRepository.observeGestureBindings().catch { emit(emptyList()) },
        privacyRepository.observePermissionStates().catch { emit(emptyList()) },
        pluginRegistry.observePlugins().catch { emit(emptyList()) },
    ) { theme, gestures, permissions, plugins ->
        SurfaceSlice(theme, gestures, permissions, plugins)
    }

    private val runtimeSlice = combine(
        exportedBackup,
        refreshing,
    ) { backup, isRefreshing ->
        RuntimeSlice(backup, isRefreshing)
    }

    val uiState = combine(
        smartSlice,
        surfaceSlice,
        runtimeSlice,
    ) { slice, surface, runtime ->
        OrbitUiState(
            apps = slice.apps,
            predictions = slice.predictions,
            query = slice.query,
            searchResults = slice.results,
            theme = surface.theme,
            gestures = surface.gestures,
            focusProfiles = slice.focusProfiles,
            privacyPermissions = surface.permissions,
            plugins = surface.plugins,
            dashboardInsights = slice.insights,
            exportedBackup = runtime.exportedBackup,
            isRefreshing = runtime.isRefreshing,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = OrbitUiState(),
    )

    init {
        refreshApps()
    }

    fun onQueryChanged(value: String) {
        query.value = value
    }

    fun refreshApps() {
        viewModelScope.launch {
            refreshing.value = true
            runCatching { appRepository.refreshInstalledApps() }
            refreshing.value = false
        }
    }

    fun launchApp(app: InstalledApp) {
        viewModelScope.launch {
            appRepository.launchApp(app)
        }
    }

    fun saveTheme(theme: ThemePreset) {
        viewModelScope.launch {
            themeRepository.saveTheme(theme.copy(id = "orbit_custom", name = "Custom Orbit"))
        }
    }

    fun saveGestureBinding(binding: GestureBinding) {
        viewModelScope.launch {
            gestureRepository.saveGestureBinding(binding)
        }
    }

    fun toggleFocusProfile(profile: FocusProfile) {
        viewModelScope.launch {
            productivityRepository.toggleFocusProfile(profile.id)
        }
    }

    fun exportBackup() {
        viewModelScope.launch {
            exportedBackup.value = runCatching { backupRepository.exportBackup() }
                .getOrElse { """{"error":"${it.message.orEmpty()}"}""" }
        }
    }

    fun restoreBackup(rawBackup: String) {
        viewModelScope.launch {
            runCatching { backupRepository.restoreBackup(rawBackup) }
            exportedBackup.value = null
        }
    }

    private fun buildInsights(
        apps: List<InstalledApp>,
        activeProfile: FocusProfile?,
        predictions: List<ScoredApp>,
    ): List<DashboardInsight> = listOf(
        DashboardInsight(
            id = "apps",
            title = "Indexed apps",
            value = apps.size.toString(),
            trend = "Offline app graph",
        ),
        DashboardInsight(
            id = "focus",
            title = "Focus mode",
            value = activeProfile?.name ?: "Off",
            trend = activeProfile?.let { "${it.pomodoroMinutes} min rhythm" } ?: "Ready",
        ),
        DashboardInsight(
            id = "prediction",
            title = "Smart dock",
            value = predictions.size.toString(),
            trend = "On-device heuristic",
        ),
    )
}
