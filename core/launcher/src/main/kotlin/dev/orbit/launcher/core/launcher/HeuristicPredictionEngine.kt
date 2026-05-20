package dev.orbit.launcher.core.launcher

import dev.orbit.launcher.core.domain.PredictionEngine
import dev.orbit.launcher.core.model.InstalledApp
import dev.orbit.launcher.core.model.PredictionContext
import dev.orbit.launcher.core.model.ScoredApp
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject
import kotlin.math.ln

class HeuristicPredictionEngine @Inject constructor() : PredictionEngine {
    override fun predict(apps: List<InstalledApp>, context: PredictionContext): List<ScoredApp> {
        val hour = Instant.ofEpochMilli(context.nowEpochMillis)
            .atZone(ZoneId.systemDefault())
            .hour
        val activeFocus = context.activeFocusProfile

        return apps
            .filterNot { it.isHidden }
            .map { app ->
                val recency = app.lastLaunchEpochMillis?.let { lastLaunch ->
                    val ageHours = ((context.nowEpochMillis - lastLaunch).coerceAtLeast(0L) / 3_600_000f)
                    (1f / (1f + ageHours / 12f)).coerceIn(0f, 1f)
                } ?: 0.15f
                val frequency = (ln(app.launchCount.coerceAtLeast(0) + 1f) / 5f).coerceIn(0f, 1f)
                val focusBoost = if (activeFocus?.allowedCategories?.contains(app.category) == true) 0.24f else 0f
                val dayPartBoost = when (hour) {
                    in 5..10 -> if (app.label.contains("calendar", ignoreCase = true)) 0.12f else 0f
                    in 11..17 -> if (app.category.name in setOf("PRODUCTIVITY", "COMMUNICATION")) 0.08f else 0f
                    in 18..23 -> if (app.category.name in setOf("CREATIVE", "WELLNESS")) 0.08f else 0f
                    else -> 0f
                }
                val score = (recency * 0.45f + frequency * 0.35f + focusBoost + dayPartBoost).coerceIn(0f, 1f)
                ScoredApp(app = app, score = score, reason = reasonFor(recency, frequency, focusBoost))
            }
            .sortedWith(compareByDescending<ScoredApp> { it.score }.thenBy { it.app.label.lowercase() })
            .take(context.maxResults)
    }

    private fun reasonFor(recency: Float, frequency: Float, focusBoost: Float): String = when {
        focusBoost > 0f -> "Matches current focus"
        recency > 0.55f -> "Recently opened"
        frequency > 0.45f -> "Frequently used"
        else -> "Ready in Orbit"
    }
}
