package de.wilk.watchlist.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.wilk.watchlist.data.model.User
import de.wilk.watchlist.data.repository.WatchlistRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileSelectViewModel : ViewModel() {

    private val repository = WatchlistRepository()

    private val _users = MutableStateFlow<List<User>>(emptyList())
    val users: StateFlow<List<User>> = _users.asStateFlow()

    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            _loading.value = true
            try {
                _users.value = repository.getUsers()
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message ?: "Profile konnten nicht geladen werden"
            } finally {
                _loading.value = false
            }
        }
    }

    fun createProfile(displayName: String, onCreated: (User) -> Unit) {
        viewModelScope.launch {
            try {
                val user = repository.createUser(displayName)
                _users.value = _users.value + user
                _error.value = null
                onCreated(user)
            } catch (e: Exception) {
                _error.value = e.message ?: "Profil konnte nicht angelegt werden"
            }
        }
    }
}
