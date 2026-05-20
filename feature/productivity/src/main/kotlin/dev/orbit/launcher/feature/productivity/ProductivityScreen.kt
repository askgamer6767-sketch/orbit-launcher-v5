package dev.orbit.launcher.feature.productivity

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.orbit.launcher.core.model.DashboardInsight
import dev.orbit.launcher.core.model.FocusProfile
import dev.orbit.launcher.core.ui.components.OrbitChip
import dev.orbit.launcher.core.ui.components.OrbitGlassSurface
import dev.orbit.launcher.core.ui.components.OrbitMetricCard
import dev.orbit.launcher.core.ui.components.SectionHeader

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductivityScreen(
    profiles: List<FocusProfile>,
    insights: List<DashboardInsight>,
    onToggleProfile: (FocusProfile) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionHeader(
            title = "Focus Constellations",
            subtitle = "Local productivity modes that reshape suggestions and reduce visual noise",
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            insights.forEach { insight ->
                OrbitMetricCard(
                    title = insight.title,
                    value = insight.value,
                    trend = insight.trend,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        OrbitGlassSurface(modifier = Modifier.weight(1f), alpha = 0.62f) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                items(profiles, key = { it.id }) { profile ->
                    FocusRow(profile, onToggleProfile)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FocusRow(
    profile: FocusProfile,
    onToggleProfile: (FocusProfile) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleProfile(profile) }
            .padding(16.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.CenterFocusStrong, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column(Modifier.weight(1f)) {
                Text(profile.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(profile.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.64f))
            }
            Switch(checked = profile.enabled, onCheckedChange = { onToggleProfile(profile) })
        }
        Spacer(Modifier.height(10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            profile.allowedCategories.forEach { category ->
                OrbitChip(category.name.lowercase().replaceFirstChar(Char::uppercase), selected = profile.enabled)
            }
            OrbitChip("${profile.pomodoroMinutes} min")
        }
    }
}
