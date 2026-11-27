package de.wilk.watchlist.data.model

import kotlinx.serialization.Serializable

@Serializable
data class TmdbResult(
    val tmdbId: Long,
    val name: String,
    val releaseDate: String? = null,
    val category: String,
)
