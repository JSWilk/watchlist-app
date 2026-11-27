package de.wilk.watchlist.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import de.wilk.watchlist.data.UserSession
import de.wilk.watchlist.data.model.RatingResponse
import de.wilk.watchlist.data.model.Title
import de.wilk.watchlist.data.repository.WatchlistRepository
import de.wilk.watchlist.ui.theme.LocalWatchlistColors
import kotlinx.coroutines.launch

@Composable
fun TitleRow(
    title: Title,
    onToggleWatched: () -> Unit,
    onRemove: () -> Unit,
    repository: WatchlistRepository = WatchlistRepository(),
) {
    val colors = LocalWatchlistColors.current
    val titleId = title.id
    var showRating by remember { mutableStateOf(false) }
    var ratings by remember { mutableStateOf(emptyList<RatingResponse>()) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(showRating, titleId) {
        if (showRating && titleId != null) {
            ratings = runCatching { repository.getRatings(titleId) }.getOrDefault(emptyList())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(colors.surface)
            .padding(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title.name,
                    color = if (title.watched) colors.muted else colors.onBackground,
                )
                val meta = listOfNotNull(
                    title.lengthMinutes?.let { "$it min" },
                    title.provider,
                ).joinToString(" · ")
                if (meta.isNotBlank()) {
                    Text(meta, color = colors.muted, style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (title.watched) "✅" else "⬜", modifier = Modifier.clickable(onClick = onToggleWatched))
                Text("⭐", modifier = Modifier.clickable { showRating = !showRating })
                Text("🗑️", modifier = Modifier.clickable(onClick = onRemove))
            }
        }

        if (showRating && titleId != null) {
            Column(modifier = Modifier.padding(top = 8.dp)) {
                val myRating = ratings.find { it.userId == UserSession.userId }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    (1..5).forEach { n ->
                        Text(
                            "★",
                            color = if (myRating != null && n <= myRating.value) colors.accent else colors.muted,
                            modifier = Modifier.clickable {
                                scope.launch {
                                    runCatching { repository.setRating(titleId, n) }
                                    ratings = runCatching { repository.getRatings(titleId) }.getOrDefault(ratings)
                                }
                            },
                        )
                    }
                }
                ratings.forEach {
                    Text("${it.displayName}: ${it.value}/5", color = colors.muted, style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
                }
                if (ratings.isEmpty()) {
                    Text("Noch keine Bewertung", color = colors.muted, style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}
