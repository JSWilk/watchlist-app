package de.wilk.watchlist.ui.addtitle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.wilk.watchlist.data.model.TmdbResult
import de.wilk.watchlist.data.model.Watchlist
import de.wilk.watchlist.data.repository.WatchlistRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AddTitleViewModel : ViewModel() {

    private val repository = WatchlistRepository()

    private val _watchlists = MutableStateFlow<List<Watchlist>>(emptyList())
    val watchlists: StateFlow<List<Watchlist>> = _watchlists.asStateFlow()

    private val _tmdbResults = MutableStateFlow<List<TmdbResult>>(emptyList())
    val tmdbResults: StateFlow<List<TmdbResult>> = _tmdbResults.asStateFlow()

    private val _tmdbError = MutableStateFlow<String?>(null)
    val tmdbError: StateFlow<String?> = _tmdbError.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _success = MutableStateFlow<String?>(null)
    val success: StateFlow<String?> = _success.asStateFlow()

    init {
        viewModelScope.launch {
            _watchlists.value = runCatching { repository.getWatchlists() }.getOrDefault(emptyList())
        }
    }

    fun searchTmdb(query: String, category: String) {
        viewModelScope.launch {
            _tmdbError.value = null
            try {
                _tmdbResults.value = repository.searchTmdb(query, category)
            } catch (e: Exception) {
                _tmdbError.value = e.message ?: "TMDb-Suche fehlgeschlagen"
            }
        }
    }

    suspend fun fetchRuntime(tmdbId: Long, category: String): Int? =
        runCatching { repository.getTmdbRuntime(tmdbId, category) }.getOrNull()

    fun clearTmdbResults() {
        _tmdbResults.value = emptyList()
    }

    fun submit(
        name: String,
        category: String,
        lengthMinutes: Int?,
        provider: String?,
        watchlistIds: List<Long>,
        onDone: () -> Unit,
    ) {
        viewModelScope.launch {
            _error.value = null
            _success.value = null
            try {
                repository.addTitle(name, category, lengthMinutes, provider, watchlistIds)
                _success.value = "\"$name\" hinzugefügt"
                onDone()
            } catch (e: Exception) {
                _error.value = e.message ?: "Titel konnte nicht hinzugefügt werden"
            }
        }
    }
}
