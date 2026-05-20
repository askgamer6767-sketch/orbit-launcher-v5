package dev.orbit.launcher.feature.themes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.orbit.launcher.core.model.MotionStyle
import dev.orbit.launcher.core.model.ShapeStyle
import dev.orbit.launcher.core.model.ThemeMode
import dev.orbit.launcher.core.model.ThemePreset
import dev.orbit.launcher.core.ui.components.OrbitGlassSurface
import dev.orbit.launcher.core.ui.components.SectionHeader
import dev.orbit.launcher.core.ui.theme.toComposeColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemeStudioScreen(
    theme: ThemePreset,
    onThemeChanged: (ThemePreset) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionHeader(
            title = "Theme Studio",
            subtitle = "Material You, glass, shape, motion, icon scale, and AMOLED defaults",
        )

        OrbitGlassSurface(alpha = 0.62f) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Color engine", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    colorSwatches.forEach { color ->
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(color.toComposeColor())
                                .clickable {
                                    onThemeChanged(theme.copy(primaryColor = color, secondaryColor = colorSwatches.nextAfter(color)))
                                },
                        )
                    }
                }
                SettingRow("Glass blur", "Translucent surfaces with graceful Android 10 fallback") {
                    Switch(
                        checked = theme.blurEnabled,
                        onCheckedChange = { onThemeChanged(theme.copy(blurEnabled = it)) },
                    )
                }
                Text("Icon scale ${"%.2f".format(theme.iconScale)}x", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = theme.iconScale,
                    onValueChange = { onThemeChanged(theme.copy(iconScale = it)) },
                    valueRange = 0.82f..1.28f,
                )
                Text("Glass opacity ${"%.0f".format(theme.glassOpacity * 100)}%", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = theme.glassOpacity,
                    onValueChange = { onThemeChanged(theme.copy(glassOpacity = it)) },
                    valueRange = 0.42f..0.92f,
                )
            }
        }

        OrbitGlassSurface(alpha = 0.58f) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                ChipGroup(
                    title = "Mode",
                    values = ThemeMode.entries,
                    selected = theme.mode,
                    label = { it.name.lowercase().replaceFirstChar(Char::uppercase) },
                    onSelect = { onThemeChanged(theme.copy(mode = it)) },
                )
                ChipGroup(
                    title = "Shape",
                    values = ShapeStyle.entries,
                    selected = theme.shapeStyle,
                    label = { it.name.lowercase().replaceFirstChar(Char::uppercase) },
                    onSelect = { onThemeChanged(theme.copy(shapeStyle = it)) },
                )
                ChipGroup(
                    title = "Motion",
                    values = MotionStyle.entries,
                    selected = theme.motionStyle,
                    label = { it.name.lowercase().replaceFirstChar(Char::uppercase) },
                    onSelect = { onThemeChanged(theme.copy(motionStyle = it)) },
                )
            }
        }
    }
}

@Composable
private fun SettingRow(
    title: String,
    subtitle: String,
    control: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f))
        }
        control()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> ChipGroup(
    title: String,
    values: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
) {
    Column {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            values.forEach { value ->
                FilterChip(
                    selected = value == selected,
                    onClick = { onSelect(value) },
                    label = { Text(label(value)) },
                )
            }
        }
    }
}

private fun List<Long>.nextAfter(color: Long): Long {
    val index = indexOf(color).takeIf { it >= 0 } ?: 0
    return this[(index + 1) % size]
}

private val colorSwatches = listOf(
    0xFF7CF7D4,
    0xFFFFD166,
    0xFFFF6B6B,
    0xFF9AE66E,
    0xFF64B5F6,
    0xFFE7A6FF,
    0xFFFFA35C,
    0xFFFFFFFF,
)
