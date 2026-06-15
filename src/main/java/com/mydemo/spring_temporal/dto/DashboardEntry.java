package com.mydemo.spring_temporal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DashboardEntry {

    private String userId;
    private String username;
    private boolean loggedIn;

    private String destination;
    private String travelDate;
    private String bookingState;
    private String workflowId;
}
