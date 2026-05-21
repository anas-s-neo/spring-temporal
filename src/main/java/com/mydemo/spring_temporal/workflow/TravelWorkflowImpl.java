package com.mydemo.spring_temporal.workflow;

import com.mydemo.spring_temporal.activities.TravelActivities;
import com.mydemo.spring_temporal.dto.ActionSignal;
import com.mydemo.spring_temporal.dto.ActionType;
import com.mydemo.spring_temporal.dto.BookingState;
import com.mydemo.spring_temporal.dto.TravelRequest;
import io.temporal.activity.ActivityOptions;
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

    @Setter
    private boolean confirmed = false;
    @Setter
    private boolean cancelled = false;
    @Getter
    @Setter
    private boolean resumeSignal = false;

    private BookingState startFromState = BookingState.NOT_STARTED;
    private TravelRequest travelRequest;

    @Override
    public void bookTrip(TravelRequest request) {
        this.travelRequest = request;

        if (shouldExecuteStep(BookingState.FLIGHT_BOOKED)) {
            activities.bookFlight(request);
        }
        if (shouldExecuteStep(BookingState.HOTEL_BOOKED)) {
            activities.bookHotel(request);
        }

        if (shouldExecuteStep(BookingState.TRANSPORT_ARRANGED)) {
            activities.arrangeTransport(request);
        }

//        Workflow.await(Duration.ofMinutes(2), () -> confirmed || cancelled);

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
        } else {
            activities.confirmBooking(request);
        }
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