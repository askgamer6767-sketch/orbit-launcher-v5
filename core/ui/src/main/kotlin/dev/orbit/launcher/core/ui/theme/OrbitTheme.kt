package dev.orbit.launcher.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.orbit.launcher.core.model.ShapeStyle
import dev.orbit.launcher.core.model.ThemeMode
import dev.orbit.launcher.core.model.ThemePreset

@Composable
fun OrbitTheme(
    themePreset: ThemePreset,
    content: @Composable () -> Unit,
) {
    val dark = when (themePreset.mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK,
        ThemeMode.AMOLED -> true
    }
    val colors = orbitColorScheme(themePreset, dark)
    MaterialTheme(
        colorScheme = colors,
        shapes = orbitShapes(themePreset.shapeStyle),
        content = content,
    )
}

fun Long.toComposeColor(): Color = Color(toInt())

private fun orbitColorScheme(theme: ThemePreset, dark: Boolean): ColorScheme {
    val primary = theme.primaryColor.toComposeColor()
    val secondary = theme.secondaryColor.toComposeColor()
    val surface = theme.surfaceColor.toComposeColor()
    return if (dark) {
        darkColorScheme(
            primary = primary,
            secondary = secondary,
            background = if (theme.mode == ThemeMode.AMOLED) Color.Black else surface,
            surface = surface,
            surfaceVariant = surface.copy(alpha = 0.78f),
            onPrimary = Color(0xFF041210),
            onSecondary = Color(0xFF1C1300),
            onBackground = Color(0xFFEAF7F2),
            onSurface = Color(0xFFEAF7F2),
        )
    } else {
        lightColorScheme(
            primary = primary,
            secondary = secondary,
            background = Color(0xFFF8FAF8),
            surface = Color.White,
            surfaceVariant = Color(0xFFE6F0EC),
            onPrimary = Color(0xFF02201B),
            onSecondary = Color(0xFF231800),
            onBackground = Color(0xFF141817),
            onSurface = Color(0xFF141817),
        )
    }
}

private fun orbitShapes(style: ShapeStyle): Shapes {
    val medium: CornerBasedShape = when (style) {
        ShapeStyle.ROUNDED -> RoundedCornerShape(8.dp)
        ShapeStyle.SQUIRCLE -> RoundedCornerShape(18.dp)
        ShapeStyle.CUT -> RoundedCornerShape(topStart = 2.dp, topEnd = 18.dp, bottomEnd = 2.dp, bottomStart = 18.dp)
        ShapeStyle.CIRCLE -> RoundedCornerShape(28.dp)
    }
    return Shapes(
        extraSmall = RoundedCornerShape(6.dp),
        small = RoundedCornerShape(8.dp),
        medium = medium,
        large = medium,
        extraLarge = RoundedCornerShape(28.dp),
    )
}
