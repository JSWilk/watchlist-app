package de.wilk.watchlist.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import de.wilk.watchlist.ui.theme.LocalWatchlistColors

@Composable
fun WatchlistDetailScreen(
    category: String,
    watchlistId: Long?,
    watchlistName: String,
    onBack: () -> Unit,
) {
    val colors = LocalWatchlistColors.current
    val factory = remember(category, watchlistId) {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                WatchlistDetailViewModel(category, watchlistId) as T
        }
    }
    val viewModel: WatchlistDetailViewModel = viewModel(key = "$category-$watchlistId", factory = factory)

    val titles by viewModel.titles.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()
    val filters by viewModel.filters.collectAsState()
    val picked by viewModel.picked.collectAsState()
    val pickError by viewModel.pickError.collectAsState()

    Column(modifier = Modifier.fillMaxSize().background(colors.background).padding(20.dp)) {
        Text("← Zurück", color = colors.accent, modifier = Modifier.clickable(onClick = onBack))
        Text(
            watchlistName,
            color = colors.onBackground,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = 8.dp, bottom = 12.dp),
        )
        error?.let { Text(it, color = colors.danger, modifier = Modifier.padding(bottom = 8.dp)) }

        OutlinedTextField(
            value = filters.search,
            onValueChange = { viewModel.setFilters(filters.copy(search = it)) },
            placeholder = { Text("Suchen…") },
            modifier = Modifier.fillMaxWidth(),
        )

        Row(modifier = Modifier.padding(top = 10.dp, bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip("Alle", filters.watched == null, colors) { viewModel.setFilters(filters.copy(watched = null)) }
            FilterChip("Ungesehen", filters.watched == false, colors) { viewModel.setFilters(filters.copy(watched = false)) }
            FilterChip("Gesehen", filters.watched == true, colors) { viewModel.setFilters(filters.copy(watched = true)) }
        }

        Button(
            onClick = { viewModel.pickRandom() },
            colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = colors.background),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("🎲 Zufälliger Pick")
        }
        pickError?.let { Text(it, color = colors.danger, modifier = Modifier.padding(top = 4.dp)) }

        picked?.let { title ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surface)
                    .padding(16.dp),
            ) {
                Text("Dein Pick: ${title.name}", color = colors.onBackground)
                Row(modifier = Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Jetzt ansehen", color = colors.accent, modifier = Modifier.clickable { viewModel.markPickedWatched() })
                    Text("Neuer Film", color = colors.accent, modifier = Modifier.clickable { viewModel.pickRandom() })
                    Text("Schließen", color = colors.muted, modifier = Modifier.clickable { viewModel.dismissPick() })
                }
            }
        }

        Column(modifier = Modifier.padding(top = 16.dp)) {
            if (loading) {
                CircularProgressIndicator(color = colors.accent)
            } else if (titles.isEmpty()) {
                Text("Keine Titel gefunden.", color = colors.muted)
            } else {
                titles.forEach { title ->
                    TitleRow(
                        title = title,
                        onToggleWatched = { viewModel.toggleWatched(title) },
                        onRemove = { viewModel.removeTitle(title) },
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterChip(label: String, selected: Boolean, colors: de.wilk.watchlist.ui.theme.WatchlistColors, onClick: () -> Unit) {
    Text(
        label,
        color = if (selected) colors.background else colors.onBackground,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) colors.accent else colors.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    )
}
