package dev.orbit.launcher.feature.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.orbit.launcher.core.model.FocusProfile
import dev.orbit.launcher.core.model.InstalledApp
import dev.orbit.launcher.core.model.LauncherSection
import dev.orbit.launcher.core.model.ScoredApp
import dev.orbit.launcher.core.ui.components.AppGlyph
import dev.orbit.launcher.core.ui.components.EmptyState
import dev.orbit.launcher.core.ui.components.OrbitGlassSurface
import dev.orbit.launcher.core.ui.components.OrbitSearchField
import dev.orbit.launcher.core.ui.components.SectionHeader

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    apps: List<InstalledApp>,
    predictions: List<ScoredApp>,
    focusProfile: FocusProfile?,
    query: String,
    onQueryChange: (String) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onOpenSection: (LauncherSection) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Orbit",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                )
                Text(
                    text = focusProfile?.let { "${it.name} constellation active" } ?: "Android reimagined for fast intent",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = { onOpenSection(LauncherSection.SETTINGS) }) {
                Icon(Icons.Rounded.Tune, contentDescription = "Settings")
            }
        }

        OrbitSearchField(
            query = query,
            onQueryChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = "Orbit Search",
        )

        Spacer(Modifier.height(14.dp))

        OrbitGlassSurface(alpha = 0.66f) {
            Column(Modifier.padding(16.dp)) {
                SectionHeader(
                    title = "Adaptive Dock",
                    subtitle = "Predicted locally from recent use and focus context",
                    actionLabel = "Privacy",
                    onAction = { onOpenSection(LauncherSection.PRIVACY) },
                )
                Spacer(Modifier.height(12.dp))
                if (predictions.isEmpty()) {
                    EmptyState(
                        title = "Learning locally",
                        body = "Launch a few apps and Orbit will shape this row on device.",
                    )
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(predictions.size) { index ->
                            val scored = predictions[index]
                            PredictionChip(scored, onLaunchApp)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        OrbitGlassSurface(
            modifier = Modifier.weight(1f),
            alpha = 0.58f,
        ) {
            Column(Modifier.fillMaxSize().padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SectionHeader(
                        title = "Home Grid",
                        subtitle = "Dynamic 5-column layout with room for infinite pages and widgets",
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { onOpenSection(LauncherSection.WIDGETS) }) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = "Widgets")
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (apps.isEmpty()) {
                    EmptyState(
                        title = "No indexed apps yet",
                        body = "Refresh from settings after installing Orbit as a launcher.",
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    LazyVerticalGrid(
                        modifier = Modifier.weight(1f),
                        columns = GridCells.Adaptive(78.dp),
                        contentPadding = PaddingValues(vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(apps, key = { it.stableId }) { app ->
                            AppTile(
                                app = app,
                                onLaunchApp = onLaunchApp,
                                modifier = Modifier.animateItem(),
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Desktop unlocked",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f),
            )
            Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun PredictionChip(
    scoredApp: ScoredApp,
    onLaunchApp: (InstalledApp) -> Unit,
) {
    Column(
        modifier = Modifier
            .size(width = 96.dp, height = 110.dp)
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .clickable { onLaunchApp(scoredApp.app) }
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        AppGlyph(scoredApp.app)
        Spacer(Modifier.height(8.dp))
        Text(
            text = scoredApp.app.label,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
        Text(
            text = scoredApp.reason,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            color = MaterialTheme.colorScheme.primary,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun AppTile(
    app: InstalledApp,
    onLaunchApp: (InstalledApp) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.82f)
            .clip(MaterialTheme.shapes.large)
            .clickable { onLaunchApp(app) }
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        AppGlyph(app)
        Spacer(Modifier.height(8.dp))
        Text(
            text = app.label,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .size(5.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.58f)),
        )
    }
}
