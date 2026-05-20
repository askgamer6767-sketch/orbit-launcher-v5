package dev.orbit.launcher.core.launcher

import com.google.common.truth.Truth.assertThat
import dev.orbit.launcher.core.model.AppCategory
import dev.orbit.launcher.core.model.InstalledApp
import dev.orbit.launcher.core.model.PredictionContext
import org.junit.Test

class HeuristicPredictionEngineTest {
    private val engine = HeuristicPredictionEngine()

    @Test
    fun recentFrequentAppsRiseToTop() {
        val now = 1_700_000_000_000L
        val oldApp = app("Reader", launchCount = 1, lastLaunch = now - 10_000_000)
        val recentApp = app("Notes", launchCount = 18, lastLaunch = now - 10_000)

        val predictions = engine.predict(
            apps = listOf(oldApp, recentApp),
            context = PredictionContext(nowEpochMillis = now),
        )

        assertThat(predictions.first().app.label).isEqualTo("Notes")
    }

    private fun app(
        label: String,
        launchCount: Int,
        lastLaunch: Long,
    ) = InstalledApp(
        packageName = "dev.test.${label.lowercase()}",
        activityName = "$label.Activity",
        label = label,
        category = AppCategory.PRODUCTIVITY,
        launchCount = launchCount,
        lastLaunchEpochMillis = lastLaunch,
    )
}
