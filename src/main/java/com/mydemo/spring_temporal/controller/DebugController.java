package com.mydemo.spring_temporal.controller;

import com.mydemo.spring_temporal.dto.BookingProgress;
import com.mydemo.spring_temporal.entity.User;
import com.mydemo.spring_temporal.repository.BookingProgressRepository;
import com.mydemo.spring_temporal.repository.UserRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;

@RestController
@RequestMapping("/api/debug")
public class DebugController {

    private final UserRepository userRepository;
    private final BookingProgressRepository progressRepository;

    public DebugController(UserRepository userRepository, BookingProgressRepository progressRepository) {
        this.userRepository = userRepository;
        this.progressRepository = progressRepository;
    }

    @GetMapping("/users")
    public Collection<User> getAllUsers() {
        return userRepository.findAll();
    }

    @GetMapping("/bookings")
    public Collection<BookingProgress> getAllBookings() {
        return progressRepository.findAll();
    }

    @GetMapping("/users/{userId}")
    public User getUser(@PathVariable String userId) {
        return userRepository.findByUserId(userId).orElse(null);
    }

    @GetMapping("/bookings/{userId}")
    public BookingProgress getBooking(@PathVariable String userId) {
        return progressRepository.findByUserId(userId).orElse(null);
    }
}