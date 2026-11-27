package de.wilk.watchlist.ui.overview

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import de.wilk.watchlist.data.model.Watchlist
import de.wilk.watchlist.ui.theme.LocalWatchlistColors

@Composable
fun WatchlistOverviewScreen(
    category: String,
    onBack: () -> Unit,
    onOpenList: (Long?, String) -> Unit,
    viewModel: WatchlistOverviewViewModel = viewModel(),
) {
    val colors = LocalWatchlistColors.current
    val watchlists by viewModel.watchlists.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()
    var newName by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(colors.background).padding(20.dp)) {
        Text("← Zurück", color = colors.accent, modifier = Modifier.clickable(onClick = onBack))
        Text(
            if (category == "Serie") "Serien" else "Filme",
            color = colors.onBackground,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = 8.dp, bottom = 16.dp),
        )
        error?.let { Text(it, color = colors.danger, modifier = Modifier.padding(bottom = 8.dp)) }

        ListRow(label = "Alle", colors = colors, onClick = { onOpenList(null, "Alle") })

        if (loading) {
            CircularProgressIndicator(color = colors.accent, modifier = Modifier.padding(top = 16.dp))
        } else {
            watchlists.forEach { list ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    androidx.compose.foundation.layout.Box(modifier = Modifier.weight(1f)) {
                        ListRow(
                            label = list.name + if (list.shared) " 👥" else "",
                            colors = colors,
                            onClick = { onOpenList(list.id, list.name) },
                        )
                    }
                    Text(
                        if (list.shared) "🔓" else "🔒",
                        modifier = Modifier.clickable { viewModel.toggleShare(list) },
                    )
                    Text("🗑️", modifier = Modifier.clickable { viewModel.deleteList(list.id) })
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = newName,
                onValueChange = { newName = it },
                placeholder = { Text("Neue Liste") },
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = {
                    if (newName.isNotBlank()) {
                        viewModel.createList(newName.trim())
                        newName = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = colors.background),
            ) {
                Text("+ Liste")
            }
        }
    }
}

@Composable
private fun ListRow(label: String, colors: de.wilk.watchlist.ui.theme.WatchlistColors, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(colors.surface)
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        Text(label, color = colors.onBackground)
    }
}
