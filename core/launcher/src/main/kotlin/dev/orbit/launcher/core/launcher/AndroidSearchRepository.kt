package dev.orbit.launcher.core.launcher

import dev.orbit.launcher.core.common.FuzzyMatcher
import dev.orbit.launcher.core.common.NaturalLanguageCommandParser
import dev.orbit.launcher.core.domain.AppRepository
import dev.orbit.launcher.core.domain.SearchRepository
import dev.orbit.launcher.core.model.LauncherAction
import dev.orbit.launcher.core.model.LauncherSection
import dev.orbit.launcher.core.model.SearchResult
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AndroidSearchRepository @Inject constructor(
    private val appRepository: AppRepository,
) : SearchRepository {
    override fun search(query: String): Flow<List<SearchResult>> =
        appRepository.observeInstalledApps().map { apps ->
            if (query.isBlank()) {
                settingsResults("")
            } else {
                val appResults = apps
                    .mapNotNull { app ->
                        val score = maxOf(
                            FuzzyMatcher.score(query, app.label),
                            FuzzyMatcher.score(query, app.packageName) * 0.82f,
                        )
                        if (score <= 0f) null else SearchResult.App(app, score)
                    }
                val commandResult = NaturalLanguageCommandParser.parse(query)?.let { action ->
                    SearchResult.Action(
                        id = "command:${action.label}",
                        title = action.label,
                        subtitle = "Local command",
                        action = action,
                        score = 0.96f,
                    )
                }
                (listOfNotNull(commandResult) + appResults + settingsResults(query))
                    .sortedByDescending { it.score }
                    .take(24)
            }
        }

    private fun settingsResults(query: String): List<SearchResult.Setting> =
        listOf(
            LauncherSection.THEMES to "Theme studio",
            LauncherSection.GESTURES to "Gesture studio",
            LauncherSection.PRODUCTIVITY to "Focus constellations",
            LauncherSection.WIDGETS to "Widget surfaces",
            LauncherSection.BACKUP to "Backup and restore",
            LauncherSection.PRIVACY to "Privacy dashboard",
            LauncherSection.PLUGINS to "Plugin console",
            LauncherSection.SETTINGS to "Launcher settings",
        ).mapNotNull { (section, title) ->
            val score = if (query.isBlank()) 0.1f else FuzzyMatcher.score(query, title)
            if (query.isNotBlank() && score <= 0f) {
                null
            } else {
                SearchResult.Setting(
                    id = "setting:${section.name}",
                    title = title,
                    subtitle = "Open ${section.name.lowercase()}",
                    section = section,
                    score = score,
                )
            }
        }
}
