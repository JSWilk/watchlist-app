package com.watchlist.controller;

import com.watchlist.dto.TmdbDetails;
import com.watchlist.dto.TmdbResult;
import com.watchlist.service.TmdbService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tmdb")
public class TmdbController {

    private final TmdbService tmdbService;

    public TmdbController(TmdbService tmdbService) {
        this.tmdbService = tmdbService;
    }

    @GetMapping("/search")
    public List<TmdbResult> search(@RequestParam String query, @RequestParam(required = false) String category) {
        return tmdbService.search(query, category);
    }

    @GetMapping("/{tmdbId}/details")
    public TmdbDetails getDetails(@PathVariable Long tmdbId, @RequestParam String category) {
        return tmdbService.fetchDetails(tmdbId, category);
    }
}
