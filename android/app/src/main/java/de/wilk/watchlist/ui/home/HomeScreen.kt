package de.wilk.watchlist.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import de.wilk.watchlist.ui.theme.LocalWatchlistColors

@Composable
fun HomeScreen(
    onNavigateToOverview: (String) -> Unit,
    onNavigateToAdd: (String) -> Unit,
    onSwitchProfile: () -> Unit,
) {
    val colors = LocalWatchlistColors.current

    Column(modifier = Modifier.fillMaxSize().background(colors.background).padding(20.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("🎬 Watchlist", color = colors.onBackground, style = MaterialTheme.typography.titleLarge)
            Text(
                "Profil wechseln",
                color = colors.accent,
                modifier = Modifier.clickable(onClick = onSwitchProfile),
            )
        }

        Column(
            modifier = Modifier.padding(top = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            NavTile("🎞️ Filme", colors.surface) { onNavigateToOverview("Film") }
            NavTile("📺 Serien", colors.surface) { onNavigateToOverview("Serie") }
            NavTile("➕ Hinzufügen", colors.surface) { onNavigateToAdd("Film") }
        }
    }
}

@Composable
private fun NavTile(label: String, background: androidx.compose.ui.graphics.Color, onClick: () -> Unit) {
    val colors = LocalWatchlistColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(background)
            .clickable(onClick = onClick)
            .padding(20.dp),
    ) {
        Text(label, color = colors.onBackground, style = MaterialTheme.typography.titleMedium)
    }
}
