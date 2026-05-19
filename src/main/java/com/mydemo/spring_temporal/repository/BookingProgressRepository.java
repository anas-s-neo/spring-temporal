package com.mydemo.spring_temporal.repository;

import com.mydemo.spring_temporal.dto.BookingProgress;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class BookingProgressRepository {

    private final Map<String, BookingProgress> progressMap = new ConcurrentHashMap<>();

    public void save(BookingProgress progress) {
        progressMap.put(progress.getUserId(), progress);
    }

    public Optional<BookingProgress> findByUserId(String userId) {
        return Optional.ofNullable(progressMap.get(userId));
    }

    public void deleteByUserId(String userId) {
        progressMap.remove(userId);
    }
}