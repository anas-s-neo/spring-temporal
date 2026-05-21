package com.mydemo.spring_temporal.dto;

import lombok.Data;

@Data
public class TravelCommand {
    private ActionType type;        // START (default), CONFIRM, CANCEL, SIGNUP, LOGIN, LOGOUT, RESUME
    private String userId;          // Username for auth, UserID for other actions
    private String password;        // Only for SIGNUP/LOGIN
    private TravelRequest details;  // Travel details for START
}