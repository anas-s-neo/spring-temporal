package com.mydemo.spring_temporal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TravelCommand {
    private ActionType type;
    private String userId;
    private TravelRequest details;
    private String password;
}