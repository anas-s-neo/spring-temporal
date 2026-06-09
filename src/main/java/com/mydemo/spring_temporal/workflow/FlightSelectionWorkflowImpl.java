package com.mydemo.spring_temporal.workflow;

import com.mydemo.spring_temporal.dto.AirlineSelectionResult;
import io.temporal.workflow.Workflow;

import java.time.Duration;
import java.util.List;

public class FlightSelectionWorkflowImpl implements FlightSelectionWorkflow {

    private static final List<String> AVAILABLE_AIRLINES = List.of(
            "IndiGo",
            "Air India",
            "SpiceJet"
    );

    private String selectedAirline = null;

    @Override
    public AirlineSelectionResult selectAirline(String userId) {

        Workflow.getLogger(FlightSelectionWorkflowImpl.class)
                .info("[FlightSelection] Waiting for airline choice from user: {}. Options: {}",
                        userId, AVAILABLE_AIRLINES);

        boolean receivedInTime = Workflow.await(
                Duration.ofSeconds(5),
                () -> selectedAirline != null
        );

        if (!receivedInTime || selectedAirline == null) {
            Workflow.getLogger(FlightSelectionWorkflowImpl.class)
                    .warn("[FlightSelection] User {} did not select an airline within 5 seconds. Auto-cancelling.",
                            userId);
            return new AirlineSelectionResult(null, true);
        }

        if (!AVAILABLE_AIRLINES.contains(selectedAirline)) {
            Workflow.getLogger(FlightSelectionWorkflowImpl.class)
                    .warn("[FlightSelection] User {} submitted invalid airline '{}'. Auto-cancelling.",
                            userId, selectedAirline);
            return new AirlineSelectionResult(null, false);
        }

        Workflow.getLogger(FlightSelectionWorkflowImpl.class)
                .info("[FlightSelection] User {} selected airline: {}", userId, selectedAirline);

        return new AirlineSelectionResult(selectedAirline, false);
    }

    @Override
    public void submitAirlineChoice(String airline) {
        this.selectedAirline = airline;
    }

    @Override
    public List<String> getAvailableAirlines() {
        return AVAILABLE_AIRLINES;
    }
}