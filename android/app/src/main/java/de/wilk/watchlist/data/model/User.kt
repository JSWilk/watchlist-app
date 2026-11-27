package de.wilk.watchlist.data.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: Long,
    val displayName: String,
)
