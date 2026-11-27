package de.wilk.watchlist.data.repository

import de.wilk.watchlist.data.model.AddTitleRequest
import de.wilk.watchlist.data.model.CreateListRequest
import de.wilk.watchlist.data.model.CreateUserRequest
import de.wilk.watchlist.data.model.RatingRequest
import de.wilk.watchlist.data.model.RatingResponse
import de.wilk.watchlist.data.model.ShareListRequest
import de.wilk.watchlist.data.model.Title
import de.wilk.watchlist.data.model.TmdbResult
import de.wilk.watchlist.data.model.User
import de.wilk.watchlist.data.model.Watchlist
import de.wilk.watchlist.data.model.WatchedRequest
import de.wilk.watchlist.data.network.RetrofitClient
import de.wilk.watchlist.data.network.WatchlistApiService

class WatchlistRepository(
    private val apiService: WatchlistApiService = RetrofitClient.apiService
) {
    suspend fun getUsers(): List<User> = apiService.getUsers()

    suspend fun createUser(displayName: String): User =
        apiService.createUser(CreateUserRequest(displayName))

    suspend fun getWatchlists(): List<Watchlist> = apiService.getWatchlists()

    suspend fun createWatchlist(name: String): Watchlist =
        apiService.createWatchlist(CreateListRequest(name))

    suspend fun deleteWatchlist(id: Long) {
        apiService.deleteWatchlist(id)
    }

    suspend fun shareWatchlist(id: Long, shared: Boolean): Watchlist =
        apiService.shareWatchlist(id, ShareListRequest(shared))

    suspend fun getTitles(
        category: String,
        watched: Boolean? = null,
        search: String? = null,
        lengthMin: Int? = null,
        lengthMax: Int? = null,
        listId: Long? = null,
        sortBy: String? = null,
    ): List<Title> = apiService.getTitles(category, watched, search, lengthMin, lengthMax, listId, sortBy)

    suspend fun getRandomTitle(category: String, watchlistId: Long? = null): Title =
        apiService.getRandomTitle(category, watchlistId)

    suspend fun addTitle(
        name: String,
        category: String,
        lengthMinutes: Int?,
        provider: String?,
        watchlistIds: List<Long>,
    ): Title = apiService.addTitle(AddTitleRequest(name, category, lengthMinutes, provider, watchlistIds))

    suspend fun deleteTitleEverywhere(id: Long) {
        apiService.deleteTitleEverywhere(id)
    }

    suspend fun removeTitleFromWatchlist(titleId: Long, watchlistId: Long) {
        apiService.removeTitleFromWatchlist(titleId, watchlistId)
    }

    suspend fun setWatched(id: Long, watched: Boolean): Title =
        apiService.setWatched(id, WatchedRequest(watched))

    suspend fun getRatings(titleId: Long): List<RatingResponse> = apiService.getRatings(titleId)

    suspend fun setRating(titleId: Long, value: Int): RatingResponse =
        apiService.setRating(titleId, RatingRequest(value))

    suspend fun searchTmdb(query: String, category: String): List<TmdbResult> =
        apiService.searchTmdb(query, category)

    suspend fun getTmdbRuntime(tmdbId: Long, category: String): Int? =
        apiService.getTmdbRuntime(tmdbId, category)
}
