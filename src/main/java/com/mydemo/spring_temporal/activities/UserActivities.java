package com.mydemo.spring_temporal.activities;

import com.mydemo.spring_temporal.dto.AuthRequest;
import com.mydemo.spring_temporal.dto.AuthResponse;
import io.temporal.activity.ActivityInterface;

@ActivityInterface
public interface UserActivities {
    AuthResponse signUp(AuthRequest request);
    AuthResponse login(AuthRequest request);
    void logout(String userId);
}