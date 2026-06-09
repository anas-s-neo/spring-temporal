package com.mydemo.spring_temporal.workflow;

import com.mydemo.spring_temporal.activities.TravelActivities;
import com.mydemo.spring_temporal.config.WorkflowSearchAttributes;
import com.mydemo.spring_temporal.dto.*;
import io.temporal.activity.ActivityOptions;
import io.temporal.workflow.ChildWorkflowOptions;
import io.temporal.workflow.Workflow;
import lombok.Getter;
import lombok.Setter;

import java.time.Duration;

public class TravelWorkflowImpl implements TravelWorkflow {

    private final TravelActivities activities =
            Workflow.newActivityStub(TravelActivities.class,
                    ActivityOptions.newBuilder()
                            .setStartToCloseTimeout(Duration.ofSeconds(10))
                            .build());

    @Setter private boolean confirmed = false;
    @Setter private boolean cancelled = false;
    @Getter @Setter private boolean resumeSignal = false;

    private BookingState startFromState = BookingState.NOT_STARTED;
    private TravelRequest travelRequest;

    @Override
    public void bookTrip(TravelRequest request) {
        this.travelRequest = request;

        Workflow.upsertTypedSearchAttributes(WorkflowSearchAttributes.getKey("userId").valueSet(request.getUserId()));
        Workflow.upsertTypedSearchAttributes(WorkflowSearchAttributes.getKey("customId").valueSet(request.getUserId()));
        Workflow.upsertTypedSearchAttributes(WorkflowSearchAttributes.getKey("userDetails").valueSet(request.getUserDetails()));
        Workflow.upsertTypedSearchAttributes(WorkflowSearchAttributes.getKey("bookingState").valueSet(BookingState.NOT_STARTED.name()));
        Workflow.upsertTypedSearchAttributes(WorkflowSearchAttributes.getKey("randomId").valueSet(request.getRandomId()));
        Workflow.upsertTypedSearchAttributes(WorkflowSearchAttributes.getKey("demoId").valueSet(request.getRandomId()));
        Workflow.upsertTypedSearchAttributes(WorkflowSearchAttributes.getKey("demoId2").valueSet(request.getRandomId()));

        if (shouldExecuteStep(BookingState.FLIGHT_BOOKED)) {

            AirlineSelectionResult airlineResult = runAirlineSelectionSubflow(request.getUserId());

            if (!airlineResult.isSelected()) {
                Workflow.getLogger(TravelWorkflowImpl.class)
                        .warn("[TravelWorkflow] No airline selected for user: {}. Cancelling booking and logging out.",
                                request.getUserId());

                activities.cancelBooking(request);
                Workflow.upsertTypedSearchAttributes(
                        WorkflowSearchAttributes.getKey("bookingState").valueSet("CANCELLED")
                );
                return;
            }

            Workflow.getLogger(TravelWorkflowImpl.class)
                    .info("[TravelWorkflow] Airline selected: {} for user: {}. Proceeding with flight booking.",
                            airlineResult.getSelectedAirline(), request.getUserId());

            activities.bookFlight(request);
            Workflow.upsertTypedSearchAttributes(
                    WorkflowSearchAttributes.getKey("bookingState").valueSet(BookingState.FLIGHT_BOOKED.name())
            );
            Workflow.getLogger(TravelWorkflowImpl.class)
                    .info("[SearchAttr] bookingState set to: {}", BookingState.FLIGHT_BOOKED.name());
        }

        if (shouldExecuteStep(BookingState.HOTEL_BOOKED)) {
            activities.bookHotel(request);
            Workflow.upsertTypedSearchAttributes(
                    WorkflowSearchAttributes.getKey("bookingState").valueSet(BookingState.HOTEL_BOOKED.name())
            );
            Workflow.getLogger(TravelWorkflowImpl.class)
                    .info("[SearchAttr] bookingState set to: {}", BookingState.HOTEL_BOOKED.name());
        }

        if (shouldExecuteStep(BookingState.TRANSPORT_ARRANGED)) {
            activities.arrangeTransport(request);
            Workflow.upsertTypedSearchAttributes(
                    WorkflowSearchAttributes.getKey("bookingState").valueSet(BookingState.TRANSPORT_ARRANGED.name())
            );
            Workflow.getLogger(TravelWorkflowImpl.class)
                    .info("[SearchAttr] bookingState set to: {}", BookingState.TRANSPORT_ARRANGED.name());
        }

        Workflow.await(Duration.ofMinutes(5), () -> confirmed || cancelled);

        if (cancelled || !confirmed) {
            if (!cancelled && !confirmed) {
                Workflow.getLogger(TravelWorkflowImpl.class)
                        .info("Booking auto-cancelled due to timeout for user: {}", request.getUserId());
            }
            activities.cancelTransport(request);
            activities.cancelHotel(request);
            activities.cancelFlight(request);
            activities.cancelBooking(request);
            Workflow.upsertTypedSearchAttributes(
                    WorkflowSearchAttributes.getKey("bookingState").valueSet("CANCELLED")
            );
        } else {
            activities.confirmBooking(request);
            Workflow.upsertTypedSearchAttributes(
                    WorkflowSearchAttributes.getKey("bookingState").valueSet("CONFIRMED")
            );
        }
    }

    private AirlineSelectionResult runAirlineSelectionSubflow(String userId) {
        FlightSelectionWorkflow child = Workflow.newChildWorkflowStub(
                FlightSelectionWorkflow.class,
                ChildWorkflowOptions.newBuilder()
                        .setWorkflowId("flight_selection_" + userId)
                        .setTaskQueue("TRAVEL_TASK_QUEUE")
                        .build()
        );
        return child.selectAirline(userId);
    }

    private boolean shouldExecuteStep(BookingState stepState) {
        return startFromState.ordinal() < stepState.ordinal();
    }

    public void setResumeFromState(BookingState state) {
        this.startFromState = state;
    }

    @Override
    public void onAction(ActionSignal signal) {
        if (signal.getType() == ActionType.RESUME && signal.getPayload() != null) {
            BookingState resumeState = BookingState.valueOf(signal.getPayload());
            setResumeFromState(resumeState);
            return;
        }
        signal.getType().apply(this);
    }
}