package com.watchlist.controller;

import com.watchlist.dto.AddTitleRequest;
import com.watchlist.entity.Title;
import com.watchlist.service.TitleService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/titles")
public class TitleController {

    private final TitleService titleService;

    public TitleController(TitleService titleService) {
        this.titleService = titleService;
    }

    @GetMapping
    public List<Title> getTitles(@RequestParam(required = false) String category,
                                  @RequestParam(required = false) Boolean watched,
                                  @RequestParam(required = false) String search,
                                  @RequestParam(required = false) Integer lengthMin,
                                  @RequestParam(required = false) Integer lengthMax,
                                  @RequestParam(required = false) Long listId,
                                  @RequestParam(required = false) String sortBy) {
        return titleService.searchTitles(category, watched, search, lengthMin, lengthMax, listId, sortBy);
    }

    @GetMapping("/random")
    public Title getRandomTitle(@RequestParam(required = false) String category,
                                 @RequestParam(required = false) Long watchlistId) {
        if (watchlistId != null) {
            return titleService.getRandomTitle(watchlistId);
        }
        return titleService.getRandomTitle(category);
    }

    @PostMapping
    public Title addTitle(@RequestBody AddTitleRequest request) {
        Title title = new Title();
        title.setName(request.name());
        title.setCategory(request.category());
        title.setLengthMinutes(request.lengthMinutes());
        title.setSeasons(request.seasons());
        title.setProvider(request.provider());
        return titleService.addTitleToWatchlists(title, request.watchlistIds());
    }

    @PutMapping("/{id}")
    public Title updateTitle(@PathVariable Long id, @RequestBody Title newTitle) {
        return titleService.editTitle(id, newTitle);
    }

    @DeleteMapping("/{id}")
    public void deleteTitle(@PathVariable Long id) {
        titleService.deleteTitleById(id);
    }

    @PutMapping("/{id}/watched")
    public Title setWatched(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        return titleService.setWatched(id, body.getOrDefault("watched", true));
    }

    @DeleteMapping("/{titleId}/watchlists/{watchlistId}")
    public void removeFromWatchlist(@PathVariable Long titleId, @PathVariable Long watchlistId) {
        titleService.removeTitleFromWatchlist(watchlistId, titleId);
    }
}
