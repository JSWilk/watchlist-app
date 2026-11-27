package com.watchlist.repository;

import com.watchlist.entity.Watchlist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WatchlistRepository extends JpaRepository<Watchlist, Long> {

    List<Watchlist> findByOwner_IdOrSharedTrue(Long ownerId);
}
