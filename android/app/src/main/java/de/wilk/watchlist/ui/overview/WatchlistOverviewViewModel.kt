package de.wilk.watchlist.ui.overview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.wilk.watchlist.data.model.Watchlist
import de.wilk.watchlist.data.repository.WatchlistRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WatchlistOverviewViewModel : ViewModel() {

    private val repository = WatchlistRepository()

    private val _watchlists = MutableStateFlow<List<Watchlist>>(emptyList())
    val watchlists: StateFlow<List<Watchlist>> = _watchlists.asStateFlow()

    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _loading.value = true
            try {
                _watchlists.value = repository.getWatchlists()
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message ?: "Listen konnten nicht geladen werden"
            } finally {
                _loading.value = false
            }
        }
    }

    fun createList(name: String) {
        viewModelScope.launch {
            try {
                repository.createWatchlist(name)
                load()
            } catch (e: Exception) {
                _error.value = e.message ?: "Liste konnte nicht angelegt werden"
            }
        }
    }

    fun deleteList(id: Long) {
        viewModelScope.launch {
            try {
                repository.deleteWatchlist(id)
                load()
            } catch (e: Exception) {
                _error.value = e.message ?: "Liste konnte nicht gelöscht werden"
            }
        }
    }

    fun toggleShare(list: Watchlist) {
        viewModelScope.launch {
            try {
                repository.shareWatchlist(list.id, !list.shared)
                load()
            } catch (e: Exception) {
                _error.value = e.message ?: "Freigabe konnte nicht geändert werden"
            }
        }
    }
}
