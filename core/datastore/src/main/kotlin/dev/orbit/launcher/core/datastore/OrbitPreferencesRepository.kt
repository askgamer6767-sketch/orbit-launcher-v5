package dev.orbit.launcher.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.orbit.launcher.core.domain.BackupRepository
import dev.orbit.launcher.core.domain.GestureActionRepository
import dev.orbit.launcher.core.domain.ProductivityRepository
import dev.orbit.launcher.core.domain.ThemeRepository
import dev.orbit.launcher.core.model.AppCategory
import dev.orbit.launcher.core.model.BackupPreview
import dev.orbit.launcher.core.model.FocusProfile
import dev.orbit.launcher.core.model.GestureBinding
import dev.orbit.launcher.core.model.GestureType
import dev.orbit.launcher.core.model.LauncherAction
import dev.orbit.launcher.core.model.LauncherSection
import dev.orbit.launcher.core.model.MotionStyle
import dev.orbit.launcher.core.model.ShapeStyle
import dev.orbit.launcher.core.model.ThemeMode
import dev.orbit.launcher.core.model.ThemePreset
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONObject

class OrbitPreferencesRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : ThemeRepository, GestureActionRepository, ProductivityRepository, BackupRepository {

    override fun observeTheme(): Flow<ThemePreset> = dataStore.data.map(::themeFromPreferences)

    override suspend fun saveTheme(theme: ThemePreset) {
        dataStore.edit { preferences ->
            preferences[Keys.themeId] = theme.id
            preferences[Keys.themeName] = theme.name
            preferences[Keys.primaryColor] = theme.primaryColor
            preferences[Keys.secondaryColor] = theme.secondaryColor
            preferences[Keys.surfaceColor] = theme.surfaceColor
            preferences[Keys.themeMode] = theme.mode.name
            preferences[Keys.shapeStyle] = theme.shapeStyle.name
            preferences[Keys.motionStyle] = theme.motionStyle.name
            preferences[Keys.iconScale] = theme.iconScale
            preferences[Keys.blurEnabled] = theme.blurEnabled
            preferences[Keys.glassOpacity] = theme.glassOpacity
        }
    }

    override fun observeGestureBindings(): Flow<List<GestureBinding>> =
        dataStore.data.map { preferences ->
            preferences[Keys.gestureBindings]?.decodeGestures() ?: defaultGestures
        }

    override suspend fun saveGestureBinding(binding: GestureBinding) {
        val current = dataStore.data.first()[Keys.gestureBindings]?.decodeGestures() ?: defaultGestures
        val next = current.filterNot { it.gesture == binding.gesture } + binding
        dataStore.edit { it[Keys.gestureBindings] = next.encodeGestures() }
    }

    override fun observeFocusProfiles(): Flow<List<FocusProfile>> =
        dataStore.data.map { preferences ->
            val activeId = preferences[Keys.activeFocusProfileId]
            defaultFocusProfiles.map { profile -> profile.copy(enabled = profile.id == activeId) }
        }

    override suspend fun saveFocusProfile(profile: FocusProfile) {
        if (profile.enabled) {
            dataStore.edit { it[Keys.activeFocusProfileId] = profile.id }
        }
    }

    override suspend fun toggleFocusProfile(profileId: String) {
        dataStore.edit { preferences ->
            if (preferences[Keys.activeFocusProfileId] == profileId) {
                preferences.remove(Keys.activeFocusProfileId)
            } else {
                preferences[Keys.activeFocusProfileId] = profileId
            }
        }
    }

    override suspend fun exportBackup(): String {
        val preferences = dataStore.data.first()
        val theme = themeFromPreferences(preferences)
        val gestures = preferences[Keys.gestureBindings]?.decodeGestures() ?: defaultGestures
        val activeFocusId = preferences[Keys.activeFocusProfileId].orEmpty()
        return JSONObject()
            .put("schema", 1)
            .put("exportedAtEpochMillis", Instant.now().toEpochMilli())
            .put(
                "theme",
                JSONObject()
                    .put("id", theme.id)
                    .put("name", theme.name)
                    .put("primaryColor", theme.primaryColor)
                    .put("secondaryColor", theme.secondaryColor)
                    .put("surfaceColor", theme.surfaceColor)
                    .put("mode", theme.mode.name)
                    .put("shapeStyle", theme.shapeStyle.name)
                    .put("motionStyle", theme.motionStyle.name)
                    .put("iconScale", theme.iconScale)
                    .put("blurEnabled", theme.blurEnabled)
                    .put("glassOpacity", theme.glassOpacity),
            )
            .put("gestures", gestures.encodeGestures())
            .put("activeFocusProfileId", activeFocusId)
            .toString(2)
    }

    override suspend fun previewBackup(rawBackup: String): BackupPreview {
        val json = JSONObject(rawBackup)
        val theme = json.getJSONObject("theme")
        return BackupPreview(
            exportedAtEpochMillis = json.optLong("exportedAtEpochMillis"),
            themeName = theme.optString("name", "Unknown"),
            gestureCount = json.optString("gestures").decodeGestures().size,
            focusProfileCount = defaultFocusProfiles.size,
            pluginCount = 0,
        )
    }

    override suspend fun restoreBackup(rawBackup: String) {
        val json = JSONObject(rawBackup)
        val theme = json.getJSONObject("theme")
        saveTheme(
            ThemePreset(
                id = theme.optString("id", ThemePreset.Default.id),
                name = theme.optString("name", ThemePreset.Default.name),
                primaryColor = theme.optLong("primaryColor", ThemePreset.Default.primaryColor),
                secondaryColor = theme.optLong("secondaryColor", ThemePreset.Default.secondaryColor),
                surfaceColor = theme.optLong("surfaceColor", ThemePreset.Default.surfaceColor),
                mode = enumValueOrDefault(theme.optString("mode"), ThemePreset.Default.mode),
                shapeStyle = enumValueOrDefault(theme.optString("shapeStyle"), ThemePreset.Default.shapeStyle),
                motionStyle = enumValueOrDefault(theme.optString("motionStyle"), ThemePreset.Default.motionStyle),
                iconScale = theme.optDouble("iconScale", ThemePreset.Default.iconScale.toDouble()).toFloat(),
                blurEnabled = theme.optBoolean("blurEnabled", ThemePreset.Default.blurEnabled),
                glassOpacity = theme.optDouble("glassOpacity", ThemePreset.Default.glassOpacity.toDouble()).toFloat(),
            ),
        )
        dataStore.edit { preferences ->
            preferences[Keys.gestureBindings] = json.optString("gestures", defaultGestures.encodeGestures())
            val focusId = json.optString("activeFocusProfileId")
            if (focusId.isBlank()) preferences.remove(Keys.activeFocusProfileId) else preferences[Keys.activeFocusProfileId] = focusId
        }
    }

    private fun themeFromPreferences(preferences: Preferences): ThemePreset = ThemePreset(
        id = preferences[Keys.themeId] ?: ThemePreset.Default.id,
        name = preferences[Keys.themeName] ?: ThemePreset.Default.name,
        primaryColor = preferences[Keys.primaryColor] ?: ThemePreset.Default.primaryColor,
        secondaryColor = preferences[Keys.secondaryColor] ?: ThemePreset.Default.secondaryColor,
        surfaceColor = preferences[Keys.surfaceColor] ?: ThemePreset.Default.surfaceColor,
        mode = enumValueOrDefault(preferences[Keys.themeMode], ThemePreset.Default.mode),
        shapeStyle = enumValueOrDefault(preferences[Keys.shapeStyle], ThemePreset.Default.shapeStyle),
        motionStyle = enumValueOrDefault(preferences[Keys.motionStyle], ThemePreset.Default.motionStyle),
        iconScale = preferences[Keys.iconScale] ?: ThemePreset.Default.iconScale,
        blurEnabled = preferences[Keys.blurEnabled] ?: ThemePreset.Default.blurEnabled,
        glassOpacity = preferences[Keys.glassOpacity] ?: ThemePreset.Default.glassOpacity,
    )

    private inline fun <reified T : Enum<T>> enumValueOrDefault(value: String?, default: T): T =
        runCatching { enumValueOf<T>(value.orEmpty()) }.getOrDefault(default)

    private fun String.decodeGestures(): List<GestureBinding> =
        split(";")
            .mapNotNull { encoded ->
                val parts = encoded.split("|")
                if (parts.size < 3) return@mapNotNull null
                val gesture = runCatching { GestureType.valueOf(parts[0]) }.getOrNull() ?: return@mapNotNull null
                GestureBinding(
                    gesture = gesture,
                    action = decodeAction(parts[1]),
                    enabled = parts[2].toBooleanStrictOrNull() ?: true,
                )
            }

    private fun List<GestureBinding>.encodeGestures(): String =
        joinToString(";") { "${it.gesture.name}|${it.action.encode()}|${it.enabled}" }

    private fun LauncherAction.encode(): String = when (this) {
        LauncherAction.None -> "none"
        LauncherAction.OpenSearch -> "open_search"
        LauncherAction.OpenSettings -> "open_settings"
        LauncherAction.ToggleFocusMode -> "toggle_focus"
        is LauncherAction.OpenSection -> "section:${section.name}"
        is LauncherAction.LaunchApp -> "app:$packageName/$activityName"
        is LauncherAction.RunRoutine -> "routine:$routineId"
    }

    private fun decodeAction(encoded: String): LauncherAction = when {
        encoded == "open_search" -> LauncherAction.OpenSearch
        encoded == "open_settings" -> LauncherAction.OpenSettings
        encoded == "toggle_focus" -> LauncherAction.ToggleFocusMode
        encoded.startsWith("section:") -> LauncherAction.OpenSection(
            enumValueOrDefault(encoded.removePrefix("section:"), LauncherSection.HOME),
        )
        encoded.startsWith("routine:") -> LauncherAction.RunRoutine(
            routineId = encoded.removePrefix("routine:"),
            label = "Run routine",
        )
        else -> LauncherAction.None
    }

    private object Keys {
        val themeId = stringPreferencesKey("theme_id")
        val themeName = stringPreferencesKey("theme_name")
        val primaryColor = longPreferencesKey("theme_primary_color")
        val secondaryColor = longPreferencesKey("theme_secondary_color")
        val surfaceColor = longPreferencesKey("theme_surface_color")
        val themeMode = stringPreferencesKey("theme_mode")
        val shapeStyle = stringPreferencesKey("theme_shape_style")
        val motionStyle = stringPreferencesKey("theme_motion_style")
        val iconScale = floatPreferencesKey("theme_icon_scale")
        val blurEnabled = booleanPreferencesKey("theme_blur_enabled")
        val glassOpacity = floatPreferencesKey("theme_glass_opacity")
        val gestureBindings = stringPreferencesKey("gesture_bindings")
        val activeFocusProfileId = stringPreferencesKey("active_focus_profile_id")
    }

    private companion object {
        val defaultGestures = listOf(
            GestureBinding(GestureType.SWIPE_UP, LauncherAction.OpenSearch),
            GestureBinding(GestureType.DOUBLE_TAP, LauncherAction.ToggleFocusMode),
            GestureBinding(GestureType.SWIPE_DOWN, LauncherAction.OpenSection(LauncherSection.PRODUCTIVITY)),
            GestureBinding(GestureType.PINCH_IN, LauncherAction.OpenSection(LauncherSection.THEMES)),
        )

        val defaultFocusProfiles = listOf(
            FocusProfile(
                id = "deep_work",
                name = "Deep Work",
                description = "Prioritize tools, notes, calendar, and communication triage.",
                allowedCategories = setOf(AppCategory.PRODUCTIVITY, AppCategory.COMMUNICATION, AppCategory.LEARNING),
                pomodoroMinutes = 50,
            ),
            FocusProfile(
                id = "study",
                name = "Study",
                description = "Surface learning apps and reduce entertainment clutter.",
                allowedCategories = setOf(AppCategory.LEARNING, AppCategory.PRODUCTIVITY),
                pomodoroMinutes = 25,
            ),
            FocusProfile(
                id = "create",
                name = "Create",
                description = "Keep creative tools, references, and capture apps within reach.",
                allowedCategories = setOf(AppCategory.CREATIVE, AppCategory.PRODUCTIVITY),
                pomodoroMinutes = 45,
            ),
        )
    }
}
