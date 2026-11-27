package de.wilk.watchlist.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Farbrollen passend zum dunklen Design der Watchlist-Web-App. */
data class WatchlistColors(
    val background: Color,
    val surface: Color,
    val border: Color,
    val onBackground: Color,
    val muted: Color,
    val accent: Color,
    val danger: Color,
    val success: Color,
)

val DarkWatchlistColors = WatchlistColors(
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    border = Color(0xFF333333),
    onBackground = Color(0xFFEEEEEE),
    muted = Color(0xFF999999),
    accent = Color(0xFFE07B39),
    danger = Color(0xFFD9534F),
    success = Color(0xFF5CB85C),
)

val LocalWatchlistColors = staticCompositionLocalOf { DarkWatchlistColors }
