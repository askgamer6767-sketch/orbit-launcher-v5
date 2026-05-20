package dev.orbit.launcher.feature.gestures

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.orbit.launcher.core.model.GestureBinding
import dev.orbit.launcher.core.ui.components.OrbitGlassSurface
import dev.orbit.launcher.core.ui.components.SectionHeader

@Composable
fun GestureStudioScreen(
    bindings: List<GestureBinding>,
    onBindingChanged: (GestureBinding) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(18.dp),
    ) {
        SectionHeader(
            title = "Gesture Studio",
            subtitle = "Map double taps, swipes, pinches, and multi-finger gestures to safe launcher actions",
        )
        Spacer(Modifier.height(14.dp))
        OrbitGlassSurface(modifier = Modifier.weight(1f), alpha = 0.62f) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                items(bindings, key = { it.gesture.name }) { binding ->
                    GestureRow(
                        binding = binding,
                        onToggle = { onBindingChanged(binding.copy(enabled = it)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun GestureRow(
    binding: GestureBinding,
    onToggle: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle(!binding.enabled) }
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.TouchApp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Column(Modifier.weight(1f)) {
            Text(
                text = binding.gesture.name.lowercase().replace("_", " ").replaceFirstChar(Char::uppercase),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = binding.action.label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.64f),
            )
        }
        Switch(checked = binding.enabled, onCheckedChange = onToggle)
    }
}
