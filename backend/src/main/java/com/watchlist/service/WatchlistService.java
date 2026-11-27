package com.watchlist.service;

import com.watchlist.entity.User;
import com.watchlist.entity.Watchlist;
import com.watchlist.repository.UserRepository;
import com.watchlist.repository.WatchlistRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WatchlistService {

    private final WatchlistRepository repository;
    private final UserRepository userRepository;

    public WatchlistService(WatchlistRepository repository, UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    public Watchlist getWatchlistById(Long watchlistId) {
        return repository.findById(watchlistId).orElseThrow();
    }

    public List<Watchlist> getVisibleWatchlists(Long userId) {
        return repository.findByOwner_IdOrSharedTrue(userId);
    }

    public void deleteWatchlist(Long watchlistId) {
        repository.deleteById(watchlistId);
    }

    public Watchlist editWatchlist(Watchlist oldWatchlist, Watchlist newWatchlist) {
        oldWatchlist.setName(newWatchlist.getName());
        return repository.save(oldWatchlist);
    }

    public Watchlist createWatchlist(String name, Long ownerId) {
        User owner = userRepository.findById(ownerId).orElseThrow();
        Watchlist watchlist = new Watchlist();
        watchlist.setName(name);
        watchlist.setOwner(owner);
        watchlist.setShared(false);
        return repository.save(watchlist);
    }

    public Watchlist setShared(Long watchlistId, boolean shared) {
        Watchlist watchlist = getWatchlistById(watchlistId);
        watchlist.setShared(shared);
        return repository.save(watchlist);
    }
}
