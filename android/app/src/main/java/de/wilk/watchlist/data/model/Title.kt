package de.wilk.watchlist.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Title(
    val id: Long? = null,
    val name: String,
    val category: String,
    val lengthMinutes: Int? = null,
    val provider: String? = null,
    val watched: Boolean = false,
)
