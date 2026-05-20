package dev.orbit.launcher.feature.search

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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.orbit.launcher.core.model.SearchResult
import dev.orbit.launcher.core.ui.components.AppGlyph
import dev.orbit.launcher.core.ui.components.EmptyState
import dev.orbit.launcher.core.ui.components.OrbitGlassSurface
import dev.orbit.launcher.core.ui.components.OrbitSearchField
import dev.orbit.launcher.core.ui.components.SectionHeader

@Composable
fun SearchScreen(
    query: String,
    results: List<SearchResult>,
    onQueryChange: (String) -> Unit,
    onResultSelected: (SearchResult) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(18.dp),
    ) {
        SectionHeader(
            title = "Orbit Command Palette",
            subtitle = "Apps, settings, focus actions, and natural-language shortcuts",
        )
        Spacer(Modifier.height(14.dp))
        OrbitSearchField(query = query, onQueryChange = onQueryChange)
        Spacer(Modifier.height(14.dp))
        OrbitGlassSurface(
            modifier = Modifier.weight(1f),
            alpha = 0.62f,
        ) {
            if (results.isEmpty()) {
                EmptyState(
                    title = "Ask for an action",
                    body = "Try 'focus mode', 'theme', or the name of an app.",
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(results, key = { it.id }) { result ->
                        SearchRow(result, onResultSelected)
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchRow(
    result: SearchResult,
    onResultSelected: (SearchResult) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onResultSelected(result) }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        when (result) {
            is SearchResult.App -> AppGlyph(result.app)
            is SearchResult.Action -> Icon(Icons.Rounded.Bolt, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            is SearchResult.Setting -> Icon(Icons.Rounded.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = result.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = result.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f))
    }
}
