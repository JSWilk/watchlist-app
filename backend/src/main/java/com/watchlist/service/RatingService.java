package com.watchlist.service;

import com.watchlist.dto.RatingResponse;
import com.watchlist.entity.Rating;
import com.watchlist.entity.Title;
import com.watchlist.entity.User;
import com.watchlist.repository.RatingRepository;
import com.watchlist.repository.TitleRepository;
import com.watchlist.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RatingService {

    private final RatingRepository repository;
    private final TitleRepository titleRepository;
    private final UserRepository userRepository;

    public RatingService(RatingRepository repository, TitleRepository titleRepository, UserRepository userRepository) {
        this.repository = repository;
        this.titleRepository = titleRepository;
        this.userRepository = userRepository;
    }

    public List<RatingResponse> getRatingsForTitle(Long titleId) {
        return repository.findByTitle_Id(titleId).stream()
                .map(r -> new RatingResponse(r.getUser().getId(), r.getUser().getDisplayName(), r.getValue()))
                .toList();
    }

    public RatingResponse setRating(Long titleId, Long userId, Integer value) {
        if (value == null || value < 1 || value > 5) {
            throw new IllegalArgumentException("Bewertung muss zwischen 1 und 5 liegen");
        }
        Rating rating = repository.findByTitle_IdAndUser_Id(titleId, userId).orElseGet(() -> {
            Title title = titleRepository.findById(titleId).orElseThrow();
            User user = userRepository.findById(userId).orElseThrow();
            Rating r = new Rating();
            r.setTitle(title);
            r.setUser(user);
            return r;
        });
        rating.setValue(value);
        Rating saved = repository.save(rating);
        return new RatingResponse(saved.getUser().getId(), saved.getUser().getDisplayName(), saved.getValue());
    }
}
