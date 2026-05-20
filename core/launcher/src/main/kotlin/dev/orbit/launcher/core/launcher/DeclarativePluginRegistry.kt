package dev.orbit.launcher.core.launcher

import dev.orbit.launcher.core.domain.PluginRegistry
import dev.orbit.launcher.core.model.LauncherPlugin
import dev.orbit.launcher.core.model.PluginCapability
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class DeclarativePluginRegistry @Inject constructor() : PluginRegistry {
    override fun observePlugins(): Flow<List<LauncherPlugin>> = flowOf(
        listOf(
            LauncherPlugin(
                id = "orbit.local-ai",
                name = "Local AI Provider API",
                description = "Future slot for on-device models that can enrich predictions without cloud calls.",
                capabilities = setOf(PluginCapability.LOCAL_AI_PROVIDER, PluginCapability.SEARCH_PROVIDER),
                enabled = false,
            ),
            LauncherPlugin(
                id = "orbit.theme-pack",
                name = "Theme Pack API",
                description = "Marketplace-ready manifest surface for icon packs, palettes, and motion presets.",
                capabilities = setOf(PluginCapability.THEME_PACK),
                enabled = false,
            ),
            LauncherPlugin(
                id = "orbit.routines",
                name = "Safe Routines API",
                description = "Declarative routines that can open apps, toggle focus, and navigate Orbit surfaces.",
                capabilities = setOf(PluginCapability.ROUTINE_ACTION, PluginCapability.WIDGET_SOURCE),
                enabled = true,
            ),
        ),
    )
}
