package dev.orbit.launcher.core.common

import dev.orbit.launcher.core.model.LauncherAction
import dev.orbit.launcher.core.model.LauncherSection

object NaturalLanguageCommandParser {
    fun parse(query: String): LauncherAction? {
        val normalized = query.normalizeForSearch()
        return when {
            normalized in searchPhrases -> LauncherAction.OpenSearch
            normalized in focusPhrases -> LauncherAction.ToggleFocusMode
            normalized in settingsPhrases -> LauncherAction.OpenSettings
            normalized.contains("theme") || normalized.contains("color") ->
                LauncherAction.OpenSection(LauncherSection.THEMES)
            normalized.contains("gesture") || normalized.contains("swipe") ->
                LauncherAction.OpenSection(LauncherSection.GESTURES)
            normalized.contains("privacy") || normalized.contains("permission") ->
                LauncherAction.OpenSection(LauncherSection.PRIVACY)
            normalized.contains("backup") || normalized.contains("restore") ->
                LauncherAction.OpenSection(LauncherSection.BACKUP)
            normalized.contains("widget") ->
                LauncherAction.OpenSection(LauncherSection.WIDGETS)
            normalized.contains("plugin") || normalized.contains("extension") ->
                LauncherAction.OpenSection(LauncherSection.PLUGINS)
            else -> null
        }
    }

    private val searchPhrases = setOf("search", "find", "open search", "command palette")
    private val focusPhrases = setOf("focus", "focus mode", "start focus", "study mode", "work mode")
    private val settingsPhrases = setOf("settings", "launcher settings", "customize")
}
