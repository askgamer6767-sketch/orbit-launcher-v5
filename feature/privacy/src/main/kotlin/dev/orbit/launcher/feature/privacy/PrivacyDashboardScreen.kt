package dev.orbit.launcher.feature.privacy

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.orbit.launcher.core.model.PrivacyPermissionState
import dev.orbit.launcher.core.ui.components.OrbitGlassSurface
import dev.orbit.launcher.core.ui.components.SectionHeader

@Composable
fun PrivacyDashboardScreen(
    permissions: List<PrivacyPermissionState>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(18.dp),
    ) {
        SectionHeader(
            title = "Privacy Dashboard",
            subtitle = "No telemetry by default. Sensitive capabilities stay opt-in and local-first.",
        )
        Spacer(Modifier.height(14.dp))
        OrbitGlassSurface(modifier = Modifier.weight(1f), alpha = 0.62f) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                items(permissions, key = { it.kind.name }) { permission ->
                    PermissionRow(permission)
                }
            }
        }
    }
}

@Composable
private fun PermissionRow(permission: PrivacyPermissionState) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (permission.granted) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
            contentDescription = null,
            tint = if (permission.granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
        )
        Column(Modifier.weight(1f)) {
            Text(permission.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(permission.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.64f))
            Text("Used for: ${permission.requiredFor}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
        Text(
            text = if (permission.granted) "On" else "Off",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
        )
    }
}
