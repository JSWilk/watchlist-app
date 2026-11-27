package de.wilk.watchlist.ui.addtitle

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import de.wilk.watchlist.ui.theme.LocalWatchlistColors
import kotlinx.coroutines.launch

@Composable
fun AddTitleScreen(
    initialCategory: String,
    onBack: () -> Unit,
    viewModel: AddTitleViewModel = viewModel(),
) {
    val colors = LocalWatchlistColors.current
    val scope = rememberCoroutineScope()

    var category by remember { mutableStateOf(initialCategory) }
    var name by remember { mutableStateOf("") }
    var lengthMinutes by remember { mutableStateOf("") }
    var provider by remember { mutableStateOf("") }
    var selectedLists by remember { mutableStateOf(setOf<Long>()) }
    var tmdbQuery by remember { mutableStateOf("") }

    val watchlists by viewModel.watchlists.collectAsState()
    val tmdbResults by viewModel.tmdbResults.collectAsState()
    val tmdbError by viewModel.tmdbError.collectAsState()
    val error by viewModel.error.collectAsState()
    val success by viewModel.success.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
    ) {
        Text("← Zurück", color = colors.accent, modifier = Modifier.clickable(onClick = onBack))
        Text(
            "Titel hinzufügen",
            color = colors.onBackground,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = 8.dp, bottom = 16.dp),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(colors.surface)
                .padding(14.dp),
        ) {
            Text("Über TMDb suchen", color = colors.onBackground, style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = tmdbQuery,
                    onValueChange = { tmdbQuery = it },
                    placeholder = { Text("Titel suchen…") },
                    modifier = Modifier.weight(1f),
                )
                Button(onClick = { viewModel.searchTmdb(tmdbQuery.trim(), category) }) {
                    Text("Suchen")
                }
            }
            tmdbError?.let { Text(it, color = colors.danger, modifier = Modifier.padding(top = 6.dp)) }
            tmdbResults.forEach { result ->
                Text(
                    "${result.name} ${result.releaseDate?.take(4)?.let { "($it)" } ?: ""} — ${result.category}",
                    color = colors.accent,
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .clickable {
                            name = result.name
                            category = result.category
                            scope.launch {
                                viewModel.fetchRuntime(result.tmdbId, result.category)?.let {
                                    lengthMinutes = it.toString()
                                }
                            }
                            viewModel.clearTmdbResults()
                            tmdbQuery = ""
                        },
                )
            }
        }

        Column(modifier = Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Film", "Serie").forEach { c ->
                    Text(
                        c,
                        color = if (category == c) colors.background else colors.onBackground,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (category == c) colors.accent else colors.surface)
                            .clickable { category = c }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }
            }

            OutlinedTextField(
                value = lengthMinutes,
                onValueChange = { lengthMinutes = it },
                label = { Text("Länge (Minuten)") },
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = provider,
                onValueChange = { provider = it },
                label = { Text("Anbieter") },
                modifier = Modifier.fillMaxWidth(),
            )

            Text("Zu Listen hinzufügen", color = colors.muted, modifier = Modifier.padding(top = 6.dp))
            watchlists.forEach { list ->
                Row(
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    modifier = Modifier.clickable {
                        selectedLists = if (selectedLists.contains(list.id)) {
                            selectedLists - list.id
                        } else {
                            selectedLists + list.id
                        }
                    },
                ) {
                    Checkbox(checked = selectedLists.contains(list.id), onCheckedChange = null)
                    Text(list.name, color = colors.onBackground)
                }
            }

            error?.let { Text(it, color = colors.danger) }
            success?.let { Text(it, color = colors.success) }

            Button(
                onClick = {
                    viewModel.submit(
                        name = name,
                        category = category,
                        lengthMinutes = lengthMinutes.toIntOrNull(),
                        provider = provider.ifBlank { null },
                        watchlistIds = selectedLists.toList(),
                    ) {
                        name = ""
                        lengthMinutes = ""
                        provider = ""
                        selectedLists = emptySet()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = colors.background),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Hinzufügen")
            }
        }
    }
}
