package com.mydemo.spring_temporal.workflow;

import com.mydemo.spring_temporal.dto.AirlineSelectionResult;
import io.temporal.workflow.QueryMethod;
import io.temporal.workflow.SignalMethod;
import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;

import java.util.List;

@WorkflowInterface
public interface FlightSelectionWorkflow {

    @WorkflowMethod 
    AirlineSelectionResult selectAirline(String userId);
    @SignalMethod
    void submitAirlineChoice(String airline);

    @QueryMethod
    List<String> getAvailableAirlines();
}