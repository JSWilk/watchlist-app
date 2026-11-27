package de.wilk.watchlist.data.model

import kotlinx.serialization.Serializable

@Serializable
data class AddTitleRequest(
    val name: String,
    val category: String,
    val lengthMinutes: Int? = null,
    val provider: String? = null,
    val watchlistIds: List<Long> = emptyList(),
)

@Serializable
data class CreateUserRequest(val displayName: String)

@Serializable
data class CreateListRequest(val name: String)

@Serializable
data class ShareListRequest(val shared: Boolean)

@Serializable
data class WatchedRequest(val watched: Boolean)

@Serializable
data class RatingRequest(val value: Int)
