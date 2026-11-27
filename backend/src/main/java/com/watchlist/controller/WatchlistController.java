package com.watchlist.controller;

import com.watchlist.entity.Watchlist;
import com.watchlist.service.WatchlistService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/watchlists")
public class WatchlistController {

    private final WatchlistService watchlistService;

    public WatchlistController(WatchlistService watchlistService) {
        this.watchlistService = watchlistService;
    }

    @PostMapping
    public Watchlist createWatchlist(@RequestBody Map<String, String> body,
                                      @RequestHeader("X-User-Id") Long userId) {
        return watchlistService.createWatchlist(body.get("name"), userId);
    }

    @GetMapping
    public List<Watchlist> getVisibleWatchlists(@RequestHeader("X-User-Id") Long userId) {
        return watchlistService.getVisibleWatchlists(userId);
    }

    @GetMapping("/{id}")
    public Watchlist getWatchlistById(@PathVariable Long id) {
        return watchlistService.getWatchlistById(id);
    }

    @DeleteMapping("/{id}")
    public void deleteWatchlistById(@PathVariable Long id) {
        watchlistService.deleteWatchlist(id);
    }

    @PutMapping("/{id}")
    public Watchlist updateWatchlist(@PathVariable Long id, @RequestBody Watchlist newWatchlist) {
        Watchlist oldWatchlist = watchlistService.getWatchlistById(id);
        return watchlistService.editWatchlist(oldWatchlist, newWatchlist);
    }

    @PutMapping("/{id}/share")
    public Watchlist shareWatchlist(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        return watchlistService.setShared(id, body.getOrDefault("shared", true));
    }
}
