package com.mydemo.spring_temporal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkflowVisibilityEntry {

    private String workflowId;
    private String runId;
    private String status;
    private String startTime;
    private String closeTime;

    private String userId;
    private String bookingState;
    private String userDetails;
    private String randomId;
}
