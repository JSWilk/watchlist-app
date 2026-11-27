package de.wilk.watchlist.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.wilk.watchlist.data.model.Title
import de.wilk.watchlist.data.repository.WatchlistRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DetailFilters(
    val search: String = "",
    val watched: Boolean? = null,
    val lengthMin: Int? = null,
    val lengthMax: Int? = null,
    val sortBy: String? = null,
)

class WatchlistDetailViewModel(
    private val category: String,
    private val watchlistId: Long?,
    private val repository: WatchlistRepository = WatchlistRepository()
) : ViewModel() {

    private val _titles = MutableStateFlow<List<Title>>(emptyList())
    val titles: StateFlow<List<Title>> = _titles.asStateFlow()

    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _filters = MutableStateFlow(DetailFilters())
    val filters: StateFlow<DetailFilters> = _filters.asStateFlow()

    private val _picked = MutableStateFlow<Title?>(null)
    val picked: StateFlow<Title?> = _picked.asStateFlow()

    private val _pickError = MutableStateFlow<String?>(null)
    val pickError: StateFlow<String?> = _pickError.asStateFlow()

    init {
        load()
    }

    fun setFilters(filters: DetailFilters) {
        _filters.value = filters
        load()
    }

    fun load() {
        viewModelScope.launch {
            _loading.value = true
            val f = _filters.value
            try {
                _titles.value = repository.getTitles(
                    category = category,
                    watched = f.watched,
                    search = f.search.ifBlank { null },
                    lengthMin = f.lengthMin,
                    lengthMax = f.lengthMax,
                    listId = watchlistId,
                    sortBy = f.sortBy,
                )
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message ?: "Titel konnten nicht geladen werden"
            } finally {
                _loading.value = false
            }
        }
    }

    fun pickRandom() {
        viewModelScope.launch {
            _pickError.value = null
            try {
                _picked.value = repository.getRandomTitle(category, watchlistId)
            } catch (e: Exception) {
                _pickError.value = e.message ?: "Kein Titel verfügbar"
            }
        }
    }

    fun dismissPick() {
        _picked.value = null
    }

    fun markPickedWatched() {
        val id = _picked.value?.id ?: return
        viewModelScope.launch {
            try {
                repository.setWatched(id, true)
                _picked.value = null
                load()
            } catch (e: Exception) {
                _pickError.value = e.message ?: "Konnte nicht als gesehen markiert werden"
            }
        }
    }

    fun toggleWatched(title: Title) {
        val id = title.id ?: return
        viewModelScope.launch {
            try {
                repository.setWatched(id, !title.watched)
                load()
            } catch (e: Exception) {
                _error.value = e.message ?: "Status konnte nicht geändert werden"
            }
        }
    }

    fun removeTitle(title: Title) {
        val id = title.id ?: return
        viewModelScope.launch {
            try {
                if (watchlistId == null) {
                    repository.deleteTitleEverywhere(id)
                } else {
                    repository.removeTitleFromWatchlist(id, watchlistId)
                }
                load()
            } catch (e: Exception) {
                _error.value = e.message ?: "Titel konnte nicht entfernt werden"
            }
        }
    }
}
