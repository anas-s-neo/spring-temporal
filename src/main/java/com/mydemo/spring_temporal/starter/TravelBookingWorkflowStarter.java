package com.mydemo.spring_temporal.starter;

import com.mydemo.spring_temporal.dto.ActionSignal;
import com.mydemo.spring_temporal.dto.ActionType;
import com.mydemo.spring_temporal.dto.TravelCommand;
import com.mydemo.spring_temporal.workflow.TravelWorkflow;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import org.springframework.stereotype.Component;

@Component
public class TravelBookingWorkflowStarter {

    private final WorkflowClient client;

    public TravelBookingWorkflowStarter(WorkflowClient client) {
        this.client = client;
    }

    public void handleCommand(TravelCommand command) {
        String workflowId = "travel_" + command.getUserId();

        if (command.getType() == ActionType.START) {
            TravelWorkflow workflow = client.newWorkflowStub(
                    TravelWorkflow.class,
                    WorkflowOptions.newBuilder()
                            .setTaskQueue("TRAVEL_TASK_QUEUE")
                            .setWorkflowId(workflowId)
                            .build()
            );
            WorkflowClient.start(workflow::bookTrip, command.getDetails());
        } else {
            TravelWorkflow workflow = client.newWorkflowStub(TravelWorkflow.class, workflowId);
            workflow.onAction(new ActionSignal(command.getType(), null));
        }
    }
}