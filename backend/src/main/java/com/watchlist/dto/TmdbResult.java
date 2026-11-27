package com.watchlist.dto;

public record TmdbResult(
        Long tmdbId,
        String name,
        String releaseDate,
        String category
) {
}
