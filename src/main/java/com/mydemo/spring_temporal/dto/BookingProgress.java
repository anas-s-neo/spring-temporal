package com.mydemo.spring_temporal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingProgress {
    private String userId;
    private BookingState currentState;
    private TravelRequest travelRequest;
    private String workflowId;
}