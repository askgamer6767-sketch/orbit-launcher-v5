package dev.orbit.launcher.core.model

enum class AppCategory {
    COMMUNICATION,
    PRODUCTIVITY,
    CREATIVE,
    LEARNING,
    ENTERTAINMENT,
    SYSTEM,
    WELLNESS,
    FINANCE,
    TRAVEL,
    OTHER
}

data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val category: AppCategory = AppCategory.OTHER,
    val installEpochMillis: Long = 0L,
    val lastLaunchEpochMillis: Long? = null,
    val launchCount: Int = 0,
    val isHidden: Boolean = false,
) {
    val stableId: String = "$packageName/$activityName"
}

data class ScoredApp(
    val app: InstalledApp,
    val score: Float,
    val reason: String,
)

sealed interface SearchResult {
    val id: String
    val title: String
    val subtitle: String
    val score: Float

    data class App(
        val app: InstalledApp,
        override val score: Float,
    ) : SearchResult {
        override val id: String = app.stableId
        override val title: String = app.label
        override val subtitle: String = app.packageName
    }

    data class Action(
        override val id: String,
        override val title: String,
        override val subtitle: String,
        val action: LauncherAction,
        override val score: Float,
    ) : SearchResult

    data class Setting(
        override val id: String,
        override val title: String,
        override val subtitle: String,
        val section: LauncherSection,
        override val score: Float,
    ) : SearchResult
}

enum class LauncherSection {
    HOME,
    SEARCH,
    THEMES,
    GESTURES,
    PRODUCTIVITY,
    WIDGETS,
    BACKUP,
    PRIVACY,
    PLUGINS,
    SETTINGS
}

enum class GestureType {
    DOUBLE_TAP,
    SWIPE_UP,
    SWIPE_DOWN,
    SWIPE_LEFT,
    SWIPE_RIGHT,
    PINCH_IN,
    PINCH_OUT,
    TWO_FINGER_SWIPE_UP,
    TWO_FINGER_SWIPE_DOWN
}

sealed interface LauncherAction {
    val label: String

    data object None : LauncherAction {
        override val label: String = "No action"
    }

    data object OpenSearch : LauncherAction {
        override val label: String = "Open Orbit Search"
    }

    data object OpenSettings : LauncherAction {
        override val label: String = "Open settings"
    }

    data object ToggleFocusMode : LauncherAction {
        override val label: String = "Toggle focus mode"
    }

    data class OpenSection(val section: LauncherSection) : LauncherAction {
        override val label: String = "Open ${section.name.lowercase().replaceFirstChar { it.uppercase() }}"
    }

    data class LaunchApp(
        val packageName: String,
        val activityName: String,
        override val label: String,
    ) : LauncherAction

    data class RunRoutine(
        val routineId: String,
        override val label: String,
    ) : LauncherAction
}

data class GestureBinding(
    val gesture: GestureType,
    val action: LauncherAction,
    val enabled: Boolean = true,
)

data class Routine(
    val id: String,
    val name: String,
    val description: String,
    val actions: List<LauncherAction>,
    val enabled: Boolean = true,
)

data class FocusProfile(
    val id: String,
    val name: String,
    val description: String,
    val allowedCategories: Set<AppCategory>,
    val mutedPackages: Set<String> = emptySet(),
    val pomodoroMinutes: Int = 25,
    val enabled: Boolean = false,
)

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    AMOLED
}

enum class ShapeStyle {
    ROUNDED,
    SQUIRCLE,
    CUT,
    CIRCLE
}

enum class MotionStyle {
    REDUCED,
    BALANCED,
    EXPRESSIVE
}

data class ThemePreset(
    val id: String,
    val name: String,
    val primaryColor: Long,
    val secondaryColor: Long,
    val surfaceColor: Long,
    val mode: ThemeMode,
    val shapeStyle: ShapeStyle,
    val motionStyle: MotionStyle,
    val iconScale: Float,
    val blurEnabled: Boolean,
    val glassOpacity: Float,
) {
    companion object {
        val Default = ThemePreset(
            id = "orbit_default",
            name = "Orbit Glass",
            primaryColor = 0xFF7CF7D4,
            secondaryColor = 0xFFFFD166,
            surfaceColor = 0xFF101418,
            mode = ThemeMode.SYSTEM,
            shapeStyle = ShapeStyle.SQUIRCLE,
            motionStyle = MotionStyle.EXPRESSIVE,
            iconScale = 1.0f,
            blurEnabled = true,
            glassOpacity = 0.72f,
        )
    }
}

enum class PermissionKind {
    CONTACTS,
    FILES,
    USAGE_STATS,
    NOTIFICATIONS,
    WIDGET_BINDING,
    APP_LOCK,
    CLOUD_SYNC
}

data class PrivacyPermissionState(
    val kind: PermissionKind,
    val title: String,
    val description: String,
    val granted: Boolean,
    val requiredFor: String,
)

data class HomePage(
    val id: String,
    val title: String,
    val gridColumns: Int,
    val gridRows: Int,
    val items: List<HomeItem>,
)

sealed interface HomeItem {
    val id: String

    data class AppShortcut(
        override val id: String,
        val app: InstalledApp,
        val column: Int,
        val row: Int,
    ) : HomeItem

    data class Widget(
        override val id: String,
        val providerPackage: String,
        val appWidgetId: Int,
        val column: Int,
        val row: Int,
        val columnSpan: Int,
        val rowSpan: Int,
    ) : HomeItem
}

data class DockState(
    val apps: List<InstalledApp>,
    val maxItems: Int = 5,
    val adaptive: Boolean = true,
)

data class LauncherPlugin(
    val id: String,
    val name: String,
    val description: String,
    val capabilities: Set<PluginCapability>,
    val enabled: Boolean,
)

enum class PluginCapability {
    SEARCH_PROVIDER,
    ROUTINE_ACTION,
    WIDGET_SOURCE,
    THEME_PACK,
    LOCAL_AI_PROVIDER,
}

data class DashboardInsight(
    val id: String,
    val title: String,
    val value: String,
    val trend: String,
)

data class BackupPreview(
    val exportedAtEpochMillis: Long,
    val themeName: String,
    val gestureCount: Int,
    val focusProfileCount: Int,
    val pluginCount: Int,
)

data class PredictionContext(
    val nowEpochMillis: Long,
    val activeFocusProfile: FocusProfile? = null,
    val maxResults: Int = 8,
)
