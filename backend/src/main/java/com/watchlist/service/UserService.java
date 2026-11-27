package com.watchlist.service;

import com.watchlist.entity.User;
import com.watchlist.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private static final int MAX_PROFILES = 2;

    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public List<User> getAllUsers() {
        return repository.findAll();
    }

    public User getUserById(Long userId) {
        return repository.findById(userId).orElseThrow();
    }

    public User createUser(String displayName) {
        if (displayName == null || displayName.isBlank()) {
            throw new IllegalArgumentException("Name darf nicht leer sein");
        }
        if (repository.count() >= MAX_PROFILES) {
            throw new IllegalStateException("Es gibt bereits " + MAX_PROFILES + " Profile");
        }
        if (repository.findByDisplayNameIgnoreCase(displayName).isPresent()) {
            throw new IllegalStateException("Ein Profil mit diesem Namen existiert bereits");
        }
        User user = new User();
        user.setDisplayName(displayName);
        return repository.save(user);
    }
}
