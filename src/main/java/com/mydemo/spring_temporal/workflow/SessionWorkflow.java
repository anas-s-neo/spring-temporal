package com.mydemo.spring_temporal.workflow;

import com.mydemo.spring_temporal.dto.BookingProgress;
import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;
import io.temporal.workflow.SignalMethod;
import io.temporal.workflow.QueryMethod;

@WorkflowInterface
public interface SessionWorkflow {

    @WorkflowMethod
    void manageSession(String userId);

    @SignalMethod
    void updateBookingProgress(BookingProgress progress);

    @QueryMethod
    BookingProgress getCurrentProgress();

    @SignalMethod
    void endSession();
}