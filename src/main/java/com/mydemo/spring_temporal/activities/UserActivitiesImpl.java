package com.mydemo.spring_temporal.activities;

import com.mydemo.spring_temporal.dto.AuthRequest;
import com.mydemo.spring_temporal.dto.AuthResponse;
import com.mydemo.spring_temporal.entity.User;
import com.mydemo.spring_temporal.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
public class UserActivitiesImpl implements UserActivities {

    private final UserRepository userRepository;

    public UserActivitiesImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public AuthResponse signUp(AuthRequest request) {
        log.info("Signing up user: {}", request.getUsername());

        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            return new AuthResponse(null, request.getUsername(),
                    "Username already exists", false);
        }

        String userId = UUID.randomUUID().toString();
        User user = new User(userId, request.getUsername(), request.getPassword(), true);
        userRepository.save(user);

        return new AuthResponse(userId, request.getUsername(), "Signup successful", true);
    }

    @Override
    public AuthResponse login(AuthRequest request) {
        log.info("Logging in user: {}", request.getUsername());

        return userRepository.findByUsername(request.getUsername())
                .filter(user -> user.getPassword().equals(request.getPassword()))
                .map(user -> {
                    userRepository.updateLoginStatus(user.getUserId(), true);
                    return new AuthResponse(user.getUserId(), request.getUsername(),
                            "Login successful", true);
                })
                .orElse(new AuthResponse(null, request.getUsername(),
                        "Invalid credentials", false));
    }

    @Override
    public void logout(String userId) {
        log.info("Logging out user: {}", userId);
        userRepository.updateLoginStatus(userId, false);
    }
}