package com.watchlist.controller;

import com.watchlist.dto.RatingResponse;
import com.watchlist.service.RatingService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/titles/{titleId}/ratings")
public class RatingController {

    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @GetMapping
    public List<RatingResponse> getRatings(@PathVariable Long titleId) {
        return ratingService.getRatingsForTitle(titleId);
    }

    @PutMapping
    public RatingResponse setRating(@PathVariable Long titleId,
                                     @RequestHeader("X-User-Id") Long userId,
                                     @RequestBody Map<String, Integer> body) {
        return ratingService.setRating(titleId, userId, body.get("value"));
    }
}
