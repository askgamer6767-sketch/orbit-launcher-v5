package dev.orbit.launcher.core.domain

import dev.orbit.launcher.core.model.BackupPreview
import dev.orbit.launcher.core.model.FocusProfile
import dev.orbit.launcher.core.model.GestureBinding
import dev.orbit.launcher.core.model.InstalledApp
import dev.orbit.launcher.core.model.LauncherPlugin
import dev.orbit.launcher.core.model.PredictionContext
import dev.orbit.launcher.core.model.PrivacyPermissionState
import dev.orbit.launcher.core.model.ScoredApp
import dev.orbit.launcher.core.model.SearchResult
import dev.orbit.launcher.core.model.ThemePreset
import kotlinx.coroutines.flow.Flow

interface AppRepository {
    fun observeInstalledApps(): Flow<List<InstalledApp>>
    suspend fun refreshInstalledApps()
    suspend fun launchApp(app: InstalledApp): Boolean
    suspend fun recordLaunch(app: InstalledApp)
}

interface SearchRepository {
    fun search(query: String): Flow<List<SearchResult>>
}

interface PredictionEngine {
    fun predict(apps: List<InstalledApp>, context: PredictionContext): List<ScoredApp>
}

interface ThemeRepository {
    fun observeTheme(): Flow<ThemePreset>
    suspend fun saveTheme(theme: ThemePreset)
}

interface GestureActionRepository {
    fun observeGestureBindings(): Flow<List<GestureBinding>>
    suspend fun saveGestureBinding(binding: GestureBinding)
}

interface ProductivityRepository {
    fun observeFocusProfiles(): Flow<List<FocusProfile>>
    suspend fun saveFocusProfile(profile: FocusProfile)
    suspend fun toggleFocusProfile(profileId: String)
}

interface PrivacyRepository {
    fun observePermissionStates(): Flow<List<PrivacyPermissionState>>
}

interface BackupRepository {
    suspend fun exportBackup(): String
    suspend fun previewBackup(rawBackup: String): BackupPreview
    suspend fun restoreBackup(rawBackup: String)
}

interface PluginRegistry {
    fun observePlugins(): Flow<List<LauncherPlugin>>
}
