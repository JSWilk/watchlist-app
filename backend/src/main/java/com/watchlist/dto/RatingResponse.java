package com.watchlist.dto;

public record RatingResponse(
        Long userId,
        String displayName,
        int value
) {
}
