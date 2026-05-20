package dev.orbit.launcher.feature.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.orbit.launcher.core.model.LauncherSection
import dev.orbit.launcher.core.ui.components.OrbitGlassSurface
import dev.orbit.launcher.core.ui.components.SectionHeader

@Composable
fun SettingsScreen(
    appCount: Int,
    onRefreshApps: () -> Unit,
    onOpenSection: (LauncherSection) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionHeader(
            title = "Launcher Settings",
            subtitle = "$appCount indexed apps. Desktop lock, icon packs, profiles, and developer surfaces live here.",
        )
        OrbitGlassSurface(alpha = 0.62f) {
            Column {
                SettingsRow("Refresh app index", "Re-scan launchable activities", onClick = onRefreshApps, icon = Icons.Rounded.Refresh)
                SettingsRow("Theme studio", "Colors, glass, shapes, motion", onClick = { onOpenSection(LauncherSection.THEMES) })
                SettingsRow("Gesture studio", "Map gestures to commands", onClick = { onOpenSection(LauncherSection.GESTURES) })
                SettingsRow("Privacy dashboard", "Review opt-in permissions", onClick = { onOpenSection(LauncherSection.PRIVACY) })
                ToggleRow("Lock desktop", "Prevents accidental grid edits", checked = false)
                ToggleRow("Adaptive dock", "Local prediction updates dock order", checked = true)
                ToggleRow("No telemetry", "Always enabled in this prototype", checked = true)
            }
        }
    }
}

@Composable
private fun SettingsRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Rounded.Settings,
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.64f))
        }
    }
}

@Composable
private fun ToggleRow(title: String, subtitle: String, checked: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.64f))
        }
        Switch(checked = checked, onCheckedChange = {}, enabled = false)
    }
    Spacer(Modifier.height(2.dp))
}
