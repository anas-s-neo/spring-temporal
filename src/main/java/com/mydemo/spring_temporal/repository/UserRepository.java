package com.mydemo.spring_temporal.repository;

import com.mydemo.spring_temporal.entity.User;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class UserRepository {

    private final Map<String, User> users = new ConcurrentHashMap<>();

    public Optional<User> findByUsername(String username) {
        return users.values().stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst();
    }

    public Optional<User> findByUserId(String userId) {
        return Optional.ofNullable(users.get(userId));
    }

    public User save(User user) {
        users.put(user.getUserId(), user);
        return user;
    }

    public void updateLoginStatus(String userId, boolean loggedIn) {
        findByUserId(userId).ifPresent(user -> {
            user.setLoggedIn(loggedIn);
            save(user);
        });
    }

    public java.util.List<User> findAll() {
        return new java.util.ArrayList<>(users.values());
    }
}