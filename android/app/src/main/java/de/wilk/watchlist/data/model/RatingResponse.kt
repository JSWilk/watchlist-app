package de.wilk.watchlist.data.model

import kotlinx.serialization.Serializable

@Serializable
data class RatingResponse(
    val userId: Long,
    val displayName: String,
    val value: Int,
)
