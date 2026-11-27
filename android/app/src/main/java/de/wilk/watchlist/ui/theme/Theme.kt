package de.wilk.watchlist.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

@Composable
fun WatchlistTheme(content: @Composable () -> Unit) {
    val wlColors = DarkWatchlistColors

    val colorScheme = darkColorScheme(
        primary = wlColors.accent,
        onPrimary = wlColors.background,
        secondary = wlColors.accent,
        background = wlColors.background,
        onBackground = wlColors.onBackground,
        surface = wlColors.surface,
        onSurface = wlColors.onBackground,
        surfaceVariant = wlColors.surface,
        onSurfaceVariant = wlColors.muted,
        outline = wlColors.border,
        error = wlColors.danger,
    )

    CompositionLocalProvider(LocalWatchlistColors provides wlColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content,
        )
    }
}
