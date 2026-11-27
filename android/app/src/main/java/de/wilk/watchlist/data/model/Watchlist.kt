package de.wilk.watchlist.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Watchlist(
    val id: Long,
    val name: String,
    val owner: User,
    val shared: Boolean = false,
)
