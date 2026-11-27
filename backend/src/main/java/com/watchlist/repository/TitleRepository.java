package com.watchlist.repository;

import com.watchlist.entity.Title;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface TitleRepository extends JpaRepository<Title, Long>, JpaSpecificationExecutor<Title> {

    Optional<Title> findByNameIgnoreCaseAndCategory(String name, String category);

    List<Title> findByCategoryAndWatchedFalse(String category);

    List<Title> findByCategory(String category);

    List<Title> findByWatchedFalse();
}
