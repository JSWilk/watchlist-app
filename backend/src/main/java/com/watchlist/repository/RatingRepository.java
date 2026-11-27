package com.watchlist.repository;

import com.watchlist.entity.Rating;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RatingRepository extends JpaRepository<Rating, Long> {

    Optional<Rating> findByTitle_IdAndUser_Id(Long titleId, Long userId);

    List<Rating> findByTitle_Id(Long titleId);
}
