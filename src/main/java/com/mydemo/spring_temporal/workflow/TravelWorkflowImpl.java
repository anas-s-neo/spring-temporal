package com.mydemo.spring_temporal.workflow;

import com.mydemo.spring_temporal.activities.TravelActivities;
import com.mydemo.spring_temporal.dto.ActionSignal;
import com.mydemo.spring_temporal.dto.TravelRequest;
import io.temporal.activity.ActivityOptions;
import io.temporal.workflow.Workflow;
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

    @Override
    public void bookTrip(TravelRequest request) {
        activities.bookFlight(request);
        activities.bookHotel(request);
        activities.arrangeTransport(request);


        Workflow.await(Duration.ofMinutes(2), () -> confirmed || cancelled);

        if (cancelled || !confirmed) {

            if (!cancelled && !confirmed) {

                Workflow.getLogger(TravelWorkflowImpl.class)
                        .info("Booking auto-cancelled due to timeout for user: {}", request.getUserId());
            }
            activities.cancelFlight(request);
            activities.cancelHotel(request);
            activities.cancelTransport(request);
            activities.cancelBooking(request);
        } else {

            activities.confirmBooking(request);
        }
    }

    @Override
    public void onAction(ActionSignal signal) {
        signal.getType().apply(this);
    }
}