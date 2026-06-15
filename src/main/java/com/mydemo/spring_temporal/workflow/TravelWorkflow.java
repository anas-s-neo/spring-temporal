package com.mydemo.spring_temporal.workflow;

import com.mydemo.spring_temporal.dto.ActionSignal;
import com.mydemo.spring_temporal.dto.TravelRequest;
import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;
import io.temporal.workflow.SignalMethod;

@WorkflowInterface
public interface TravelWorkflow {

    @WorkflowMethod
    void bookTrip(TravelRequest request);

    @SignalMethod
    void onAction(ActionSignal signal);

    @SignalMethod
    void  requestAirlineSelection();

}
