package com.mydemo.spring_temporal.dto;

import lombok.Data;

@Data
public class TravelCommand {
    private ActionType type;
    private String userId;
    private String password;
    private TravelRequest details;
}